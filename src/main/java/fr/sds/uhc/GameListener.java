package fr.sds.uhc;

import fr.sds.uhc.roles.Role;
import fr.sds.uhc.roles.ChevaliersRoles;
import fr.sds.uhc.roles.PechesRoles;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.Material;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.world.PortalCreateEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;

public class GameListener implements Listener {

    private final GameManager game;

    public GameListener(GameManager game) {
        this.game = game;
    }

    private Role roleOf(Player p) {
        if (!game.isPlaying() || !game.isRolesGiven()) {
            return null;
        }
        GamePlayer gp = game.get(p);
        return (gp != null && gp.isAlive()) ? gp.getRole() : null;
    }

    // ------------------------------------------------------------------ connexion

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        final Player p = e.getPlayer();
        if (!game.isPlaying()) {
            return;
        }
        GamePlayer gp = game.get(p);
        if (gp == null || !gp.isAlive()) {
            p.setGameMode(GameMode.SPECTATOR);
            p.sendMessage("§7Une partie est en cours : vous êtes spectateur.");
            return;
        }
        if (game.isRolesGiven() && !gp.isRevealed()) {
            game.reveal(gp);
        }
    }

    // ------------------------------------------------------------------ dégâts

    /** Toutes les sources de dégâts (chute, feu...). */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player)) {
            return;
        }
        Player p = (Player) e.getEntity();
        if (game.getState() != GameManager.State.PLAYING) {
            if (game.getState() == GameManager.State.WAITING) {
                e.setCancelled(true);
            }
            return;
        }
        GamePlayer gp = game.get(p);
        if (gp == null || !gp.isAlive() || game.isInvincible()) {
            e.setCancelled(true);
            return;
        }
        Role r = roleOf(p);
        if (r != null) {
            r.onDamage(e, p);
        }
    }

    /** Combats entre joueurs : PvP, passifs d'attaque et de défense. */
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onDamageByEntity(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player) || !game.isPlaying()) {
            return;
        }
        Player victim = (Player) e.getEntity();
        Entity damager = e.getDamager();
        String cloneOwner = SacredTreasures.cloneOwner(damager);
        if (cloneOwner != null) {
            GamePlayer gv = game.get(victim);
            if (victim.getUniqueId().toString().equals(cloneOwner) || gv == null || !gv.isAlive()) {
                e.setCancelled(true);
            } else {
                e.setDamage(SacredTreasures.CLONE_DAMAGE);
            }
            return;
        }
        Player attacker = null;
        boolean melee = false;
        if (damager instanceof Player) {
            attacker = (Player) damager;
            melee = true;
        } else if (damager instanceof Projectile && ((Projectile) damager).getShooter() instanceof Player) {
            attacker = (Player) ((Projectile) damager).getShooter();
        }
        if (attacker == null || attacker.equals(victim)) {
            return;
        }
        if (!game.isPvp()) {
            e.setCancelled(true);
            return;
        }
        GamePlayer ga = game.get(attacker);
        if (ga == null || !ga.isAlive()) {
            e.setCancelled(true);
            return;
        }
        if (GameManager.isPowerDamage()) {
            return;
        }
        if (damager.hasMetadata(SacredTreasures.HERRITT_ARROW)) {
            e.setDamage(SacredTreasures.HERRITT_ARROW_DAMAGE);
        }
        if (melee && game.isRolesGiven()) {
            SacredTreasures.onMelee(e, attacker, victim);
        }
        Role ra = roleOf(attacker);
        if (ra != null) {
            ra.onAttack(e, attacker, victim, melee);
        }
        Role rv = roleOf(victim);
        if (rv != null && !e.isCancelled()) {
            rv.onDefend(e, victim, attacker, melee);
        }
    }

    /** Dernier mot avant la mort (Immortalité de Ban). */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFinalDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player)) {
            return;
        }
        Player p = (Player) e.getEntity();
        Role r = roleOf(p);
        if (r != null) {
            r.onFinalDamage(e, p);
        }
    }

    // ------------------------------------------------------------------ mort

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        final Player p = e.getEntity();
        GamePlayer gp = game.get(p);
        if (!game.isPlaying() || gp == null || !gp.isAlive()) {
            return;
        }
        e.setDeathMessage(null);
        gp.snapshot(p);
        Iterator<ItemStack> it = e.getDrops().iterator();
        while (it.hasNext()) {
            ItemStack drop = it.next();
            if (Util.isPowerItem(drop) || SacredTreasures.isTreasure(drop) || PechesRoles.Hawk.isReste(drop) || ChevaliersRoles.Guila.isBow(drop)) {
                it.remove();
            }
        }
        game.handleDeath(p, p.getKiller());
        Bukkit.getScheduler().runTaskLater(game.getPlugin(), new Runnable() {
            @Override
            public void run() {
                if (p.isOnline() && p.isDead()) {
                    p.spigot().respawn();
                }
            }
        }, 2L);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        final Player p = e.getPlayer();
        GamePlayer gp = game.get(p);
        if (game.getState() == GameManager.State.WAITING || gp == null || gp.isAlive()) {
            return;
        }
        Location loc = gp.getDeathLocation();
        if (loc != null) {
            e.setRespawnLocation(loc);
        }
        Bukkit.getScheduler().runTaskLater(game.getPlugin(), new Runnable() {
            @Override
            public void run() {
                p.setGameMode(GameMode.SPECTATOR);
            }
        }, 1L);
    }

    // ------------------------------------------------------------------ pouvoir

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if ((e.getAction() == Action.LEFT_CLICK_AIR || e.getAction() == Action.LEFT_CLICK_BLOCK)
                && ChevaliersRoles.Guila.isBow(e.getItem())) {
            GamePlayer gp = game.get(e.getPlayer());
            if (game.isPlaying() && gp != null && gp.isAlive() && gp.getRole() instanceof ChevaliersRoles.Guila) {
                ((ChevaliersRoles.Guila) gp.getRole()).cycle(e.getPlayer(), e.getItem());
            }
            return;
        }
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (Util.isPowerItem(e.getItem())) {
            e.setCancelled(true);
            game.tryPower(e.getPlayer());
            return;
        }
        if (PechesRoles.Hawk.isReste(e.getItem())) {
            e.setCancelled(true);
            GamePlayer gp = game.get(e.getPlayer());
            if (game.isPlaying() && gp != null && gp.getRole() instanceof PechesRoles.Hawk) {
                ((PechesRoles.Hawk) gp.getRole()).eat(e.getPlayer(), e.getItem());
            } else {
                e.getPlayer().sendMessage("§7Seule Hawk peut manger ses restes.");
            }
            return;
        }
        if (SacredTreasures.onRightClick(e.getPlayer(), e.getItem())) {
            e.setCancelled(true);
        }
    }

    /** Empêche les effets vanilla des objets de pouvoir sur les entités (laisse, étiquette, selle...). */
    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent e) {
        if (Util.isPowerItem(e.getPlayer().getItemInHand())) {
            e.setCancelled(true);
            game.tryPower(e.getPlayer());
        }
    }

    /** Objets de pouvoir et Trésors : jamais utilisés comme ingrédient. */
    @EventHandler
    public void onCraft(PrepareItemCraftEvent e) {
        for (ItemStack it : e.getInventory().getMatrix()) {
            if (Util.isPowerItem(it) || SacredTreasures.isTreasure(it) || PechesRoles.Hawk.isReste(it) || ChevaliersRoles.Guila.isBow(it)) {
                e.getInventory().setResult(null);
                return;
            }
        }
        ItemStack result = e.getInventory().getResult();
        if (game.isPlaying() && game.getLimits().isEnabled() && game.getLimits().isForbidden(result)) {
            e.getInventory().setResult(null);
        }
    }

    // ------------------------------------------------------------------ limites de stuff

    @EventHandler(ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent e) {
        if (game.isPlaying() && game.getLimits().isEnabled()) {
            game.getLimits().capTable(e.getItem().getType(), e.getEnchantsToAdd());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onAnvil(InventoryClickEvent e) {
        if (!game.isPlaying() || !game.getLimits().isEnabled()) {
            return;
        }
        if (e.getInventory().getType() == InventoryType.ANVIL && e.getSlotType() == InventoryType.SlotType.RESULT
                && game.getLimits().isIllegal(e.getCurrentItem())) {
            e.setCancelled(true);
            if (e.getWhoClicked() instanceof Player) {
                ((Player) e.getWhoClicked()).sendMessage("§cCet enchantement dépasse les limites de la partie.");
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBrew(BrewEvent e) {
        if (!game.isPlaying() || !game.getLimits().isEnabled() || game.getLimits().allowsStrengthPotions()) {
            return;
        }
        ItemStack ingredient = e.getContents().getIngredient();
        if (ingredient != null && ingredient.getType() == Material.BLAZE_POWDER) {
            e.setCancelled(true);
        }
    }

    /** Trésors Sacrés, épées, haches et arcs ne s'usent jamais (réglage unbreakable-weapons). */
    @EventHandler
    public void onItemDamage(PlayerItemDamageEvent e) {
        ItemStack it = e.getItem();
        if (SacredTreasures.isTreasure(it)) {
            e.setCancelled(true);
            return;
        }
        if (it != null && game.getPlugin().getConfig().getBoolean("unbreakable-weapons", true)) {
            String n = it.getType().name();
            if (n.endsWith("_SWORD") || n.endsWith("_AXE") || it.getType() == Material.BOW) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        ItemStack dropped = e.getItemDrop().getItemStack();
        if (Util.isPowerItem(dropped) || SacredTreasures.isTreasure(dropped) || PechesRoles.Hawk.isReste(dropped) || ChevaliersRoles.Guila.isBow(dropped)) {
            e.setCancelled(true);
        }
    }

    // ------------------------------------------------------------------ arcs, potions, faim

    @EventHandler(ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent e) {
        if (!(e.getEntity() instanceof Player)) {
            return;
        }
        Player p = (Player) e.getEntity();
        Role r = roleOf(p);
        if (r != null) {
            r.onShoot(e, p);
        }
    }

    // ------------------------------------------------------------------ nether désactivé

    private boolean netherOff() {
        return !game.getPlugin().getConfig().getBoolean("nether", false);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent e) {
        if (netherOff() && e.getCause() == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("§cLe Nether est désactivé.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPortalCreate(PortalCreateEvent e) {
        if (netherOff() && e.getReason() == PortalCreateEvent.CreateReason.FIRE) {
            e.setCancelled(true);
        }
    }

    /** Flèches spéciales de Guila : effet sur le joueur touché. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGuilaArrow(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Projectile) || !(e.getEntity() instanceof Player)) {
            return;
        }
        Projectile pr = (Projectile) e.getDamager();
        if (!pr.hasMetadata(ChevaliersRoles.Guila.ARROW_KEY)) {
            return;
        }
        String type = pr.getMetadata(ChevaliersRoles.Guila.ARROW_KEY).get(0).asString();
        pr.removeMetadata(ChevaliersRoles.Guila.ARROW_KEY, game.getPlugin());
        ChevaliersRoles.Guila.applyHit(type, (Player) e.getEntity(), pr);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent e) {
        final Projectile pr = e.getEntity();
        if (pr.hasMetadata(SacredTreasures.HERRITT_ARROW)) {
            Bukkit.getScheduler().runTaskLater(game.getPlugin(), new Runnable() {
                @Override
                public void run() {
                    pr.remove();
                }
            }, 1L);
            return;
        }
        if (!pr.hasMetadata(ChevaliersRoles.EXPLOSIVE_KEY)) {
            return;
        }
        pr.removeMetadata(ChevaliersRoles.EXPLOSIVE_KEY, game.getPlugin());
        Location l = pr.getLocation();
        l.getWorld().createExplosion(l.getX(), l.getY(), l.getZ(), 2.0f, false, false);
        pr.remove();
    }

    @EventHandler(ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent e) {
        Role r = roleOf(e.getPlayer());
        if (r != null) {
            r.onConsume(e, e.getPlayer());
        }
    }

    /** Les clones de Lostvayne n'attaquent jamais leur invocateur ni les spectateurs. */
    @EventHandler(ignoreCancelled = true)
    public void onCloneTarget(EntityTargetLivingEntityEvent e) {
        String owner = SacredTreasures.cloneOwner(e.getEntity());
        if (owner == null || !(e.getTarget() instanceof Player)) {
            return;
        }
        Player t = (Player) e.getTarget();
        GamePlayer gt = game.get(t);
        if (t.getUniqueId().toString().equals(owner) || gt == null || !gt.isAlive()) {
            e.setCancelled(true);
        }
    }

    /** Le projectile de terre de Diane ne se pose jamais en bloc. */
    @EventHandler(ignoreCancelled = true)
    public void onEarthLand(EntityChangeBlockEvent e) {
        if (e.getEntity().hasMetadata(PechesRoles.Diane.EARTH_KEY)) {
            e.setCancelled(true);
            e.getEntity().remove();
        }
    }

    /** Un clone ne laisse rien en mourant. */
    @EventHandler
    public void onCloneDeath(EntityDeathEvent e) {
        if (SacredTreasures.cloneOwner(e.getEntity()) != null) {
            e.getDrops().clear();
            e.setDroppedExp(0);
        }
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent e) {
        if (game.getState() == GameManager.State.WAITING) {
            e.setCancelled(true);
        }
    }
}
