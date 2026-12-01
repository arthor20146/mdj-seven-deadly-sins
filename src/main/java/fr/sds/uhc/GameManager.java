package fr.sds.uhc;

import fr.sds.uhc.roles.Role;
import fr.sds.uhc.roles.RoleRegistry;
import org.bukkit.Bukkit;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.entity.Item;
import org.bukkit.entity.Entity;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class GameManager {

    public enum State { WAITING, PLAYING, ENDED }

    private static GameManager instance;
    private static boolean powerDamage;

    private final SDSUHC plugin;
    private final ScoreboardHandler scoreboards = new ScoreboardHandler();
    private final Limits limits = new Limits();
    private final Map<UUID, GamePlayer> players = new LinkedHashMap<UUID, GamePlayer>();
    private final Random random = new Random();

    private State state = State.WAITING;
    private BukkitTask task;
    private World world;
    private int seconds;
    private int episode;
    private boolean day = true;
    private boolean pvp;
    private boolean rolesGiven;

    private int episodeLength;
    private int rolesTime;
    private int pvpTime;
    private int invincibility;
    private int borderStartSize;
    private int borderFinalSize;
    private int borderShrinkTime;
    private int borderShrinkDuration;
    private int starterFood;

    public GameManager(SDSUHC plugin) {
        this.plugin = plugin;
        instance = this;
    }

    public static GameManager get() {
        return instance;
    }

    public static boolean isPowerDamage() {
        return powerDamage;
    }

    public static void setPowerDamage(boolean value) {
        powerDamage = value;
    }

    // ------------------------------------------------------------------ démarrage / arrêt

    private void loadConfig() {
        plugin.reloadConfig();
        FileConfiguration c = plugin.getConfig();
        episodeLength = Math.max(2, c.getInt("episode-minutes", 20)) * 60;
        rolesTime = c.getInt("roles-minute", 20) * 60;
        pvpTime = c.getInt("pvp-minute", 20) * 60;
        invincibility = c.getInt("invincibility-seconds", 30);
        borderStartSize = c.getInt("border.start-size", 2000);
        borderFinalSize = c.getInt("border.final-size", 200);
        borderShrinkTime = c.getInt("border.shrink-start-minute", 60) * 60;
        borderShrinkDuration = Math.max(1, c.getInt("border.shrink-duration-minutes", 40)) * 60;
        starterFood = c.getInt("starter-food", 32);
        limits.load(c);
    }

    public boolean start(CommandSender sender) {
        if (state == State.PLAYING) {
            sender.sendMessage("§cUne partie est déjà en cours.");
            return false;
        }
        loadConfig();
        List<Player> online = new ArrayList<Player>(Bukkit.getOnlinePlayers());
        int min = plugin.getConfig().getInt("min-players", 2);
        if (online.size() < min) {
            sender.sendMessage("§cIl faut au moins " + min + " joueurs pour lancer la partie.");
            return false;
        }
        if (plugin.getMaps().isPregenRunning()) {
            sender.sendMessage("§cAttends la fin de la pré-génération (§e/sds map info§c).");
            return false;
        }
        String worldName = plugin.getConfig().getString("world", "");
        world = plugin.getMaps().getWorld();
        if (world == null) {
            world = (worldName == null || worldName.isEmpty()) ? null : Bukkit.getWorld(worldName);
        }
        if (world == null) {
            world = Bukkit.getWorlds().get(0);
        }

        players.clear();
        seconds = 0;
        episode = 1;
        day = true;
        pvp = false;
        rolesGiven = false;
        allianceOpen = false;
        allianceYes.clear();

        world.setPVP(false);
        world.setGameRuleValue("naturalRegeneration", "false");
        world.setGameRuleValue("doDaylightCycle", "false");
        world.setTime(6000L);
        WorldBorder border = world.getWorldBorder();
        border.setCenter(0, 0);
        border.setSize(borderStartSize);
        border.setDamageAmount(1.0);
        border.setWarningDistance(20);

        int radius = Math.max(10, borderStartSize / 2 - 30);
        for (Player p : online) {
            players.put(p.getUniqueId(), new GamePlayer(p));
            resetPlayer(p);
            p.getInventory().addItem(new ItemStack(Material.COOKED_BEEF, starterFood));
            p.teleport(randomLocation(radius));
        }

        state = State.PLAYING;
        broadcast("§6§l» La partie commence ! §7" + players.size() + " joueurs.");
        String sc = Scenarios.activeNames(plugin);
        if (!sc.isEmpty()) {
            broadcast("§6§l» Scénarios : §e" + sc);
        }
        broadcast("§7Révélation des rôles et PvP : §f" + Util.format(Math.min(rolesTime, pvpTime)) + "§7.");
        if (limits.isEnabled()) {
            broadcast(limits.describe());
            broadcast("§7Diamant : seulement le plastron et les bottes. Pas de potion de Force ni de pomme de Notch.");
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            Util.sound(p, Sound.ENDERDRAGON_GROWL);
        }

        task = new BukkitRunnable() {
            @Override
            public void run() {
                tick();
            }
        }.runTaskTimer(plugin, 20L, 20L);
        return true;
    }

    public void stop(boolean announce) {
        if (task != null) {
            task.cancel();
            task = null;
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            scoreboards.clear(p);
            p.setAllowFlight(false);
            p.setFlying(false);
        }
        players.clear();
        state = State.WAITING;
        rolesGiven = false;
        allianceOpen = false;
        allianceYes.clear();
        if (announce) {
            broadcast("§cLa partie a été arrêtée.");
        }
    }

    private void resetPlayer(Player p) {
        p.setGameMode(GameMode.SURVIVAL);
        p.getInventory().clear();
        p.getInventory().setArmorContents(null);
        for (PotionEffect e : p.getActivePotionEffects()) {
            p.removePotionEffect(e.getType());
        }
        p.setMaxHealth(20);
        p.setHealth(20);
        p.setFoodLevel(20);
        p.setSaturation(20);
        p.setExp(0);
        p.setLevel(0);
        p.setFireTicks(0);
        p.setAllowFlight(false);
        p.setFlying(false);
    }

    public Location randomLocation(int radius) {
        int x = random.nextInt(radius * 2 + 1) - radius;
        int z = random.nextInt(radius * 2 + 1) - radius;
        int y = world.getHighestBlockYAt(x, z) + 1;
        return new Location(world, x + 0.5, y, z + 0.5);
    }

    public Location randomLocationAround(Location base, int radius) {
        World w = base.getWorld();
        int x = base.getBlockX() + random.nextInt(radius * 2 + 1) - radius;
        int z = base.getBlockZ() + random.nextInt(radius * 2 + 1) - radius;
        double limit = w.getWorldBorder().getSize() / 2 - 5;
        x = (int) Math.max(-limit, Math.min(limit, x));
        z = (int) Math.max(-limit, Math.min(limit, z));
        int y = w.getHighestBlockYAt(x, z) + 1;
        return new Location(w, x + 0.5, y, z + 0.5);
    }

    // ------------------------------------------------------------------ boucle de jeu (1 fois / seconde)

    private void tick() {
        seconds++;

        if (seconds == invincibility) {
            broadcast("§7Fin de l'invincibilité.");
        }

        boolean newDay = (seconds % episodeLength) < episodeLength / 2;
        if (newDay != day) {
            day = newDay;
            world.setTime(day ? 6000L : 18000L);
            broadcast(day ? "§e☀ Le jour se lève." : "§9☾ La nuit tombe.");
        }

        if (!pvp && seconds >= pvpTime) {
            pvp = true;
            world.setPVP(true);
            broadcast("§c§l» Le PvP est activé ! §7Les pouvoirs sont utilisables.");
        }

        if (!rolesGiven && seconds >= rolesTime) {
            assignRoles();
        }

        int newEpisode = seconds / episodeLength + 1;
        if (newEpisode != episode) {
            episode = newEpisode;
            broadcast("§6§l» Début de l'épisode " + episode);
            if (rolesGiven) {
                for (GamePlayer gp : getAlivePlayers()) {
                    Player p = gp.getPlayer();
                    if (p != null && gp.getRole() != null) {
                        gp.getRole().onEpisode(p, episode);
                    }
                }
            }
        }

        if (seconds == borderShrinkTime) {
            world.getWorldBorder().setSize(borderFinalSize, borderShrinkDuration);
            broadcast("§c§l» La bordure commence à se réduire jusqu'à " + borderFinalSize + " blocs !");
        }

        if (rolesGiven) {
            for (GamePlayer gp : getAlivePlayers()) {
                Player p = gp.getPlayer();
                if (p != null && gp.getRole() != null) {
                    gp.getRole().onSecond(p);
                }
            }
        }

        if (limits.isEnabled() && seconds % 5 == 0) {
            for (GamePlayer gp : getAlivePlayers()) {
                Player p = gp.getPlayer();
                if (p != null) {
                    limits.sweep(p);
                }
            }
        }

        for (Player p : Bukkit.getOnlinePlayers()) {
            scoreboards.update(p, sidebar(p));
        }
    }

    private List<String> sidebar(Player p) {
        List<String> l = new ArrayList<String>();
        l.add("§8§m-------------");
        l.add("§7Épisode : §f" + episode);
        l.add("§7Temps : §f" + Util.format(seconds));
        l.add("§7Joueurs : §f" + getAlivePlayers().size());
        l.add(day ? "§e☀ Jour" : "§9☾ Nuit");
        l.add("§7PvP : " + (pvp ? "§aactif" : "§f" + Util.format(pvpTime - seconds)));
        l.add("§7Bordure : §f" + (int) world.getWorldBorder().getSize());
        l.add("§0");
        GamePlayer gp = get(p);
        if (!rolesGiven) {
            l.add("§7Rôles dans : §f" + Util.format(rolesTime - seconds));
        } else if (gp != null && gp.isAlive() && gp.getRole() != null) {
            Role r = gp.getRole();
            l.add("§7Rôle : " + r.getCamp().getColor() + r.getName());
            if (r.hasPower()) {
                long left = (gp.getNextPowerAt() - System.currentTimeMillis()) / 1000L;
                l.add("§7Pouvoir : " + (left <= 0 ? "§aprêt" : "§f" + Util.format((int) left)));
            }
        } else {
            l.add("§7Spectateur");
        }
        l.add("§7§m-------------");
        return l;
    }

    // ------------------------------------------------------------------ rôles

    private void assignRoles() {
        List<GamePlayer> alive = getAlivePlayers();
        Collections.shuffle(alive, random);
        List<String> comp = plugin.getCompo().getComposition();
        for (int i = 0; i < alive.size(); i++) {
            String id;
            if (i < comp.size()) {
                id = comp.get(i);
            } else {
                id = ((i - comp.size()) % 2 == 0) ? "chevalier_sacre" : "demon_ecarlate";
            }
            Role role = RoleRegistry.create(id);
            if (role == null) {
                plugin.getLogger().warning("Rôle inconnu dans la composition : " + id);
                role = RoleRegistry.create("chevalier_sacre");
            }
            GamePlayer gp = alive.get(i);
            role.setOwner(gp);
            gp.setRole(role);
        }
        rolesGiven = true;
        broadcast("§6§l» Les rôles ont été distribués ! §7Tapez §f/sds role§7.");
        for (GamePlayer gp : alive) {
            if (gp.getPlayer() != null) {
                reveal(gp);
            }
        }
    }

    /** Annonce son rôle à un joueur (appelé à la distribution, ou à sa reconnexion). */
    public void reveal(GamePlayer gp) {
        Player p = gp.getPlayer();
        Role r = gp.getRole();
        if (p == null || r == null || gp.isRevealed()) {
            return;
        }
        gp.setRevealed(true);
        sendRoleInfo(p, r);
        if (r.hasPower()) {
            Map<Integer, ItemStack> left = p.getInventory().addItem(Util.powerItem(r));
            for (ItemStack it : left.values()) {
                p.getWorld().dropItem(p.getLocation(), it);
            }
        }
        SacredTreasures.give(p, r);
        r.onAssign(p);
        if (r.isSin()) {
            tellSins(gp, p, r);
        }
        if (r.knowsCommandments()) {
            List<String> names = new ArrayList<String>();
            for (GamePlayer o : players.values()) {
                if (o != gp && o.getRole() != null && o.getRole().knowsCommandments()) {
                    names.add(o.getName());
                }
            }
            p.sendMessage("§5Les autres Commandements : §f" + (names.isEmpty() ? "aucun" : join(names)));
        }
        Util.sound(p, Sound.LEVEL_UP);
    }

    /**
     * Meliodas connaît les pseudos des autres Péchés (sans leurs rôles) ;
     * les autres Péchés savent seulement que Meliodas les connaît, pas qui il est.
     */
    private void tellSins(GamePlayer gp, Player p, Role r) {
        if (r instanceof fr.sds.uhc.roles.PechesRoles.Meliodas) {
            List<String> names = new ArrayList<String>();
            for (GamePlayer o : players.values()) {
                if (o != gp && o.getRole() != null && o.getRole().isSin()) {
                    names.add(o.getName());
                }
            }
            java.util.Collections.shuffle(names);
            p.sendMessage("§cLes Péchés Capitaux §7(sans leurs rôles) : §f" + (names.isEmpty() ? "aucun" : join(names)));
            return;
        }
        boolean meliodasInGame = false;
        for (GamePlayer o : players.values()) {
            if (o.getRole() instanceof fr.sds.uhc.roles.PechesRoles.Meliodas) {
                meliodasInGame = true;
            }
        }
        // les Péchés ne connaissent PAS l'identité de Meliodas (en cas de trahison, il serait la cible)
        p.sendMessage(meliodasInGame
                ? "§cMeliodas connaît votre pseudo. §7Vous, vous ne savez pas qui il est."
                : "§7Meliodas n'est pas dans la partie.");

        // un allié au hasard du camp des Péchés (Péchés, Elizabeth, Hawk, Elaine), jamais Meliodas
        GamePlayer already = r instanceof fr.sds.uhc.roles.PechesRoles.Gowther
                ? ((fr.sds.uhc.roles.PechesRoles.Gowther) r).knownSin : null;
        List<GamePlayer> allies = new ArrayList<GamePlayer>();
        for (GamePlayer o : players.values()) {
            if (o != gp && o != already && o.isAlive() && o.getRole() != null
                    && o.getRole().getBaseCamp() == Camp.PECHES
                    && !(o.getRole() instanceof fr.sds.uhc.roles.PechesRoles.Meliodas)) {
                allies.add(o);
            }
        }
        if (allies.isEmpty()) {
            p.sendMessage("§7Aucun autre allié des Péchés à vous révéler.");
        } else {
            GamePlayer ally = allies.get(random.nextInt(allies.size()));
            p.sendMessage("§cUn de vos alliés §7(camp des Péchés) : §e" + ally.getName());
        }
    }

    public void sendRoleInfo(Player p, Role r) {
        p.sendMessage("§8§m------------------------------");
        p.sendMessage("§7Vous êtes " + r.getCamp().getColor() + "§l" + r.getName());
        p.sendMessage("§7Camp : " + r.getCamp().display());
        for (String line : r.getDescription()) {
            p.sendMessage("§f» " + line);
        }
        if (r instanceof fr.sds.uhc.roles.PechesRoles.Meliodas) {
            p.sendMessage("§f» Vous connaissez les pseudos des autres Péchés Capitaux, sans leurs rôles.");
        } else if (r.isSin()) {
            p.sendMessage("§f» Meliodas connaît votre pseudo, mais vous ne savez pas qui il est.");
            p.sendMessage("§f» Vous connaissez le pseudo d'un allié des Péchés au hasard (jamais Meliodas).");
        }
        if (r.hasPower()) {
            p.sendMessage("§7Pouvoir : §6" + r.getPowerName() + " §7(recharge " + Util.format(r.getCooldownSeconds()) + ")");
        }
        String goal;
        if (r.getCamp() == Camp.SOLO) {
            goal = "gagner seul.";
        } else if (r.getCamp() == Camp.MELIODAS_DEMON) {
            goal = "gagner avec Meliodas Démon.";
        } else if (r.getCamp() == Camp.QUETE_ARTHUR) {
            goal = "gagner avec Arthur et Merlin.";
        } else {
            goal = "faire gagner les " + r.getCamp().getName() + ".";
        }
        p.sendMessage("§7Objectif : §f" + goal);
        p.sendMessage("§8§m------------------------------");
    }

    public void tryPower(Player p) {
        if (state != State.PLAYING) {
            return;
        }
        GamePlayer gp = get(p);
        if (gp == null || !gp.isAlive() || gp.getRole() == null) {
            p.sendMessage("§cVous n'avez pas encore de rôle.");
            return;
        }
        Role r = gp.getRole();
        if (!r.hasPower()) {
            p.sendMessage("§cVotre rôle n'a pas de pouvoir actif.");
            return;
        }
        if (p.isSneaking() && r.onSneakPower(p)) {
            return;
        }
        if (!pvp) {
            p.sendMessage("§cLes pouvoirs s'activent en même temps que le PvP.");
            return;
        }
        long now = System.currentTimeMillis();
        if (gp.getSilencedUntil() > now) {
            p.sendMessage("§5Monspeet vous a réduit au silence. §7Encore " + Util.format((int) ((gp.getSilencedUntil() - now) / 1000L)) + ".");
            return;
        }
        if (gp.getNextPowerAt() > now) {
            p.sendMessage("§cPouvoir en recharge : §f" + Util.format((int) ((gp.getNextPowerAt() - now) / 1000L)));
            return;
        }
        if (r.usePower(p)) {
            gp.setNextPowerAt(now + r.getCooldownSeconds() * 1000L);
            p.sendMessage("§6✦ " + r.getPowerName() + " §7activé.");
        }
    }

    // ------------------------------------------------------------------ morts et victoire

    public void handleDeath(Player victim, Player killer) {
        GamePlayer gv = get(victim);
        if (gv == null || !gv.isAlive()) {
            return;
        }
        gv.setAlive(false);
        gv.setDeathLocation(victim.getLocation());
        GamePlayer gk = killer != null ? get(killer) : null;
        if (gk == gv) {
            gk = null;
        }

        String msg = "§c☠ §f" + gv.getName() + " §7est mort";
        if (rolesGiven && gv.getRole() != null) {
            Role r = gv.getRole();
            msg += ". Il était " + r.getBaseCamp().getColor() + r.getName() + " §7(" + r.getCamp().display() + "§7)";
        }
        broadcast(msg + ".");
        for (Player p : Bukkit.getOnlinePlayers()) {
            Util.sound(p, Sound.AMBIENCE_THUNDER);
        }

        if (gk != null && gk.isAlive()) {
            gk.addKill();
            if (rolesGiven && gk.getRole() != null && killer != null) {
                gk.getRole().onKill(killer, victim);
                SacredTreasures.onKill(killer);
            }
        }
        if (rolesGiven) {
            for (GamePlayer o : getAlivePlayers()) {
                if (o.getRole() != null) {
                    o.getRole().onAnyDeath(gv, gk);
                }
            }
            if (gv.getRole() != null) {
                gv.getRole().onOwnDeath(victim, gk);
            }
        }

        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                checkWin();
            }
        }, 1L);
    }

    private String winGroup(GamePlayer gp) {
        Camp c = gp.getRole().getCamp();
        return c == Camp.SOLO ? "solo:" + gp.getUuid() : c.name();
    }

    public void checkWin() {
        if (state != State.PLAYING) {
            return;
        }
        List<GamePlayer> alive = getAlivePlayers();
        if (alive.isEmpty()) {
            end("Personne", alive);
            return;
        }
        if (!rolesGiven) {
            if (alive.size() == 1) {
                end(alive.get(0).getName(), alive);
            }
            return;
        }
        Set<String> groups = new HashSet<String>();
        for (GamePlayer gp : alive) {
            groups.add(winGroup(gp));
        }
        if (groups.size() == 1) {
            Role r = alive.get(0).getRole();
            String title = r.getCamp() == Camp.SOLO ? r.getCamp().getColor() + r.getName() : r.getCamp().display();
            end(title, alive);
            return;
        }
        checkAlliance(alive, groups);
    }

    // ------------------------------------------------------------------ alliance Péchés + Chevaliers

    /** Joueurs vivants qui acceptent de gagner ensemble. */
    private final Set<UUID> allianceYes = new HashSet<UUID>();
    private boolean allianceOpen;

    private boolean allianceEnabled() {
        return plugin.getConfig().getBoolean("alliance-peches-chevaliers", true);
    }

    /** Il ne reste que des Péchés et des Chevaliers (les deux camps présents). */
    private boolean onlySinsAndKnights(Set<String> groups) {
        return groups.size() == 2 && groups.contains(Camp.PECHES.name()) && groups.contains(Camp.CHEVALIERS.name());
    }

    private void checkAlliance(List<GamePlayer> alive, Set<String> groups) {
        if (!allianceEnabled() || !onlySinsAndKnights(groups)) {
            if (allianceOpen) {
                allianceOpen = false;
                allianceYes.clear();
            }
            return;
        }
        Set<UUID> aliveIds = new HashSet<UUID>();
        for (GamePlayer gp : alive) {
            aliveIds.add(gp.getUuid());
        }
        allianceYes.retainAll(aliveIds);
        if (!allianceOpen) {
            allianceOpen = true;
            broadcast("§8§m------------------------------");
            broadcast("§6§l» Il ne reste que des " + Camp.PECHES.display() + " §6§let des " + Camp.CHEVALIERS.display() + "§6§l.");
            broadcast("§7Vous pouvez gagner ensemble : chacun tape §e/sds alliance§7.");
            broadcast("§7Si plus des 3/4 des survivants acceptent (" + (allianceNeeded(alive.size())) + "/" + alive.size() + "), victoire commune. Sinon, le combat continue jusqu'au dernier camp.");
            broadcast("§8§m------------------------------");
        }
        // victoire commune dès que plus des 3/4 des survivants acceptent
        if (allianceYes.size() * 4 > alive.size() * 3) {
            end(Camp.PECHES.display() + " §6§l& " + Camp.CHEVALIERS.display(), alive);
        }
    }

    /** Nombre d'accords nécessaires : strictement plus des 3/4 des survivants. */
    private static int allianceNeeded(int alive) {
        return alive * 3 / 4 + 1;
    }

    /** /sds alliance : accepter ou retirer son accord pour la victoire commune. */
    public void allianceVote(Player p) {
        GamePlayer gp = get(p);
        if (state != State.PLAYING || !rolesGiven || gp == null || !gp.isAlive() || gp.getRole() == null) {
            p.sendMessage("§cTu ne peux pas voter pour l'alliance maintenant.");
            return;
        }
        if (!allianceEnabled()) {
            p.sendMessage("§cL'alliance Péchés + Chevaliers est désactivée pour cette partie.");
            return;
        }
        Camp c = gp.getRole().getCamp();
        if (c != Camp.PECHES && c != Camp.CHEVALIERS) {
            p.sendMessage("§cSeuls les Péchés et les Chevaliers peuvent s'allier.");
            return;
        }
        if (!allianceOpen) {
            p.sendMessage("§cL'alliance n'est possible que quand il ne reste que des Péchés et des Chevaliers.");
            return;
        }
        List<GamePlayer> alive = getAlivePlayers();
        if (allianceYes.remove(gp.getUuid())) {
            broadcast("§c✖ §f" + gp.getName() + " §7retire son accord pour l'alliance §8(" + allianceYes.size() + " sur " + alive.size() + ", il en faut " + (allianceNeeded(alive.size())) + ")§7.");
        } else {
            allianceYes.add(gp.getUuid());
            broadcast("§a✔ §f" + gp.getName() + " §7accepte l'alliance §8(" + allianceYes.size() + " sur " + alive.size() + ", il en faut " + (allianceNeeded(alive.size())) + ")§7.");
        }
        checkWin();
    }

    private void end(String title, List<GamePlayer> winners) {
        state = State.ENDED;
        if (task != null) {
            task.cancel();
            task = null;
        }
        broadcast("§8§m------------------------------");
        broadcast("§6§l VICTOIRE : " + title);
        List<String> names = new ArrayList<String>();
        for (GamePlayer gp : winners) {
            names.add(gp.getName());
        }
        broadcast("§7Gagnants : §f" + (names.isEmpty() ? "aucun" : join(names)));
        broadcast("§7Récapitulatif des rôles :");
        for (GamePlayer gp : players.values()) {
            if (gp.getRole() != null) {
                broadcast("§7- §f" + gp.getName() + " §7: " + gp.getRole().getBaseCamp().getColor() + gp.getRole().getName()
                        + (gp.isAlive() ? "" : " §8(mort)"));
            }
        }
        broadcast("§8§m------------------------------");
        for (Player p : Bukkit.getOnlinePlayers()) {
            Util.sound(p, Sound.LEVEL_UP);
        }
    }

    // ------------------------------------------------------------------ revive

    /** Ressuscite un joueur mort : stuff, vie max et niveau rendus, retour à l'endroit de sa mort. */
    public boolean revive(CommandSender sender, Player p) {
        if (state != State.PLAYING) {
            sender.sendMessage("§cAucune partie en cours.");
            return false;
        }
        final GamePlayer gp = get(p);
        if (gp == null) {
            sender.sendMessage("§c" + p.getName() + " ne participe pas à la partie.");
            return false;
        }
        if (gp.isAlive()) {
            sender.sendMessage("§c" + p.getName() + " est déjà en vie.");
            return false;
        }
        Location loc = gp.getDeathLocation();
        if (loc == null || loc.getWorld() == null) {
            loc = world != null ? world.getSpawnLocation() : p.getLocation();
        }
        // on retire ce qui traîne au sol à l'endroit de la mort pour ne pas dupliquer le stuff
        int removed = 0;
        if (gp.getDeathContents() != null) {
            for (Entity en : loc.getWorld().getNearbyEntities(loc, 8, 8, 8)) {
                if (en instanceof Item) {
                    en.remove();
                    removed++;
                }
            }
        }
        loc = loc.getWorld().getHighestBlockAt(loc).getLocation().add(0.5, 1, 0.5);

        gp.setAlive(true);
        p.teleport(loc);
        p.setGameMode(GameMode.SURVIVAL);
        p.getInventory().clear();
        p.getInventory().setArmorContents(null);
        if (gp.getDeathContents() != null) {
            p.getInventory().setContents(gp.getDeathContents());
            p.getInventory().setArmorContents(gp.getDeathArmor());
        } else if (rolesGiven && gp.getRole() != null && gp.isRevealed()) {
            p.getInventory().addItem(Util.powerItem(gp.getRole()));
        }
        p.setMaxHealth(Math.max(2, gp.getDeathMaxHealth()));
        p.setHealth(p.getMaxHealth());
        p.setFoodLevel(20);
        p.setSaturation(10);
        p.setFireTicks(0);
        p.setLevel(gp.getDeathLevel());
        for (PotionEffect pe : p.getActivePotionEffects()) {
            p.removePotionEffect(pe.getType());
        }
        p.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 20 * 10, 4), true);
        broadcast("§a✚ §f" + gp.getName() + " §7a été ressuscité par un administrateur.");
        sender.sendMessage("§a" + gp.getName() + " est de retour en jeu" + (removed > 0 ? " §7(" + removed + " objets au sol retirés pour éviter les doublons)" : "") + ".");
        return true;
    }

    // ------------------------------------------------------------------ stuff max

    /**
     * Donne le kit de gen, rangé case par case, avec les enchantements maximum autorisés par les limites.
     * Le pouvoir et les Trésors Sacrés du joueur sont gardés.
     */
    public void giveMaxStuff(Player p) {
        if (state != State.PLAYING) {
            limits.load(plugin.getConfig()); // limites à jour même avant /sds start
        }
        PlayerInventory inv = p.getInventory();
        List<ItemStack> keep = new ArrayList<ItemStack>();
        for (ItemStack it : inv.getContents()) {
            if (it != null && (Util.isPowerItem(it) || SacredTreasures.isTreasure(it) || fr.sds.uhc.roles.PechesRoles.Hawk.isReste(it)
                    || fr.sds.uhc.roles.ChevaliersRoles.Guila.isBow(it))) {
                keep.add(it);
            }
        }
        inv.clear();

        // armure inversée : fer en haut et en bas des jambes, diamant au plastron et aux bottes
        inv.setHelmet(ench(Material.IRON_HELMET, Enchantment.PROTECTION_ENVIRONMENTAL));
        inv.setChestplate(ench(Material.DIAMOND_CHESTPLATE, Enchantment.PROTECTION_ENVIRONMENTAL));
        inv.setLeggings(ench(Material.IRON_LEGGINGS, Enchantment.PROTECTION_ENVIRONMENTAL));
        inv.setBoots(ench(Material.DIAMOND_BOOTS, Enchantment.PROTECTION_ENVIRONMENTAL));

        // barre d'action
        inv.setItem(0, maxSword());
        inv.setItem(1, new ItemStack(Material.GOLDEN_APPLE, 64));
        inv.setItem(2, maxBow());
        inv.setItem(4, new ItemStack(Material.WATER_BUCKET));
        inv.setItem(5, tool(Material.DIAMOND_PICKAXE));
        inv.setItem(6, tool(Material.DIAMOND_AXE));
        inv.setItem(7, new ItemStack(Material.GOLDEN_CARROT, 64));

        // 1re ligne : charbon, fer, seau d'eau, 3 stacks de bûches
        inv.setItem(9, new ItemStack(Material.COAL, 64));
        inv.setItem(10, new ItemStack(Material.IRON_INGOT, 64));
        inv.setItem(13, new ItemStack(Material.WATER_BUCKET));
        inv.setItem(15, new ItemStack(Material.LOG, 64));
        inv.setItem(16, new ItemStack(Material.LOG, 64));
        inv.setItem(17, new ItemStack(Material.LOG, 64));
        // 2e ligne : diamants, or, seau d'eau, 3 stacks de bûches
        inv.setItem(18, new ItemStack(Material.DIAMOND, 64));
        inv.setItem(19, new ItemStack(Material.GOLD_INGOT, 64));
        inv.setItem(22, new ItemStack(Material.WATER_BUCKET));
        inv.setItem(24, new ItemStack(Material.LOG, 64));
        inv.setItem(25, new ItemStack(Material.LOG, 64));
        inv.setItem(26, new ItemStack(Material.LOG, 64));
        // 3e ligne : épée et arc de rechange, flèches, seau d'eau
        inv.setItem(27, maxSword());
        inv.setItem(28, maxBow());
        inv.setItem(29, new ItemStack(Material.ARROW, 64));
        inv.setItem(31, new ItemStack(Material.WATER_BUCKET));

        // le pouvoir et les trésors reviennent dans les cases libres (3 et 8 en premier)
        int[] free = {3, 8, 11, 12, 14, 20, 21, 23, 30, 32, 33, 34, 35};
        int i = 0;
        for (ItemStack it : keep) {
            if (i < free.length) {
                inv.setItem(free[i++], it);
            } else {
                p.getWorld().dropItem(p.getLocation(), it);
            }
        }
        p.updateInventory();
        p.sendMessage("§a✦ Tu as reçu le stuff maximum autorisé.");
    }

    private ItemStack maxSword() {
        return ench(Material.DIAMOND_SWORD, Enchantment.DAMAGE_ALL);
    }

    /** Arc du kit : Power au maximum autorisé, sans Punch. */
    private ItemStack maxBow() {
        return ench(Material.BOW, Enchantment.ARROW_DAMAGE);
    }

    /** Outil avec les enchantements du scénario Hasty Boys : Efficacité III et Solidité II. */
    private static ItemStack tool(Material m) {
        ItemStack it = new ItemStack(m);
        it.addUnsafeEnchantment(Enchantment.DIG_SPEED, Scenarios.HASTY_EFFICIENCY);
        it.addUnsafeEnchantment(Enchantment.DURABILITY, Scenarios.HASTY_UNBREAKING);
        return it;
    }

    /** Objet enchanté au niveau maximum autorisé par les limites (rien si l'enchantement est interdit). */
    private ItemStack ench(Material type, Enchantment e) {
        ItemStack it = new ItemStack(type);
        int lvl = limits.maxLevel(type, e);
        if (lvl > 0) {
            it.addUnsafeEnchantment(e, lvl);
        }
        return it;
    }

    // ------------------------------------------------------------------ accès

    public GamePlayer get(Player p) {
        return p == null ? null : players.get(p.getUniqueId());
    }

    public GamePlayer get(UUID id) {
        return players.get(id);
    }

    public Collection<GamePlayer> getPlayers() {
        return players.values();
    }

    public List<GamePlayer> getAlivePlayers() {
        List<GamePlayer> list = new ArrayList<GamePlayer>();
        for (GamePlayer gp : players.values()) {
            if (gp.isAlive()) {
                list.add(gp);
            }
        }
        return list;
    }

    public GamePlayer findAlive(Class<? extends Role> type) {
        for (GamePlayer gp : players.values()) {
            if (gp.isAlive() && type.isInstance(gp.getRole())) {
                return gp;
            }
        }
        return null;
    }

    public void broadcast(String msg) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendMessage(msg);
        }
        Bukkit.getConsoleSender().sendMessage(msg);
    }

    public static String join(List<String> parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                sb.append("§7, §f");
            }
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    public SDSUHC getPlugin() {
        return plugin;
    }

    public Limits getLimits() {
        return limits;
    }

    public ScoreboardHandler getScoreboards() {
        return scoreboards;
    }

    public State getState() {
        return state;
    }

    public boolean isPlaying() {
        return state == State.PLAYING;
    }

    public boolean isRolesGiven() {
        return rolesGiven;
    }

    public boolean isPvp() {
        return pvp;
    }

    public boolean isDay() {
        return day;
    }

    public boolean isInvincible() {
        return state == State.PLAYING && seconds < invincibility;
    }

    public int getEpisode() {
        return episode;
    }

    public Random getRandom() {
        return random;
    }
}
