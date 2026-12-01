package fr.sds.uhc.roles;

import fr.sds.uhc.Camp;
import fr.sds.uhc.GamePlayer;
import fr.sds.uhc.Util;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

/** Camp des Péchés Capitaux : les 7 Péchés et leurs 3 alliés. */
public final class PechesRoles {

    private PechesRoles() {
    }

    // ================================================================== MELIODAS
    public static class Meliodas extends Role {
        private long counterUntil;
        private boolean demon;

        public Meliodas() {
            super("meliodas", "Meliodas", Camp.PECHES, "Full Counter", 480,
                    "Péché de la Colère, capitaine des Seven Deadly Sins.",
                    "Full Counter : pendant 5 s, renvoie à l'attaquant tous les dégâts de mêlée reçus.",
                    "Marque du Démon : si Elizabeth est morte et que vous avez 3 kills, /sds demon pour devenir Meliodas Démon (solitaire, +2 cœurs, Force I).");
        }

        @Override
        public boolean isSin() {
            return true;
        }

        @Override
        public boolean usePower(Player self) {
            counterUntil = System.currentTimeMillis() + 5000L;
            Util.sound(self, Sound.ANVIL_LAND);
            msg(self, "§cFull Counter prêt pendant 5 secondes !");
            return true;
        }

        @Override
        public void onDefend(EntityDamageByEntityEvent e, Player self, Player attacker, boolean melee) {
            if (melee && System.currentTimeMillis() < counterUntil) {
                double dmg = e.getDamage();
                e.setCancelled(true);
                Util.powerDamage(attacker, dmg, self);
                msg(attacker, "§cFull Counter ! Vos dégâts vous sont renvoyés.");
                Util.sound(self, Sound.ANVIL_LAND);
            }
        }

        @Override
        public void onSecond(Player self) {
            if (demon) {
                Util.effect(self, PotionEffectType.INCREASE_DAMAGE, 0, 60);
            }
        }

        /** Vrai si une Elizabeth est en jeu et encore en vie. Absente de la partie = condition remplie. */
        private boolean isElizabethAlive() {
            return game().findAlive(Elizabeth.class) != null;
        }

        /** Prévient Meliodas quand les deux conditions sont réunies. */
        public void checkReady(Player self) {
            if (!demon && owner.getKills() >= 3 && !isElizabethAlive()) {
                msg(self, "§4Le démon s'éveille : tapez §c/sds demon §4pour trahir les Péchés et gagner seul.");
                Util.sound(self, Sound.ENDERDRAGON_GROWL);
            }
        }

        @Override
        public void onKill(Player self, Player victim) {
            checkReady(self);
        }

        public void transform(Player self) {
            if (demon) {
                msg(self, "§cVous êtes déjà Meliodas Démon.");
                return;
            }
            int kills = owner.getKills();
            if (isElizabethAlive()) {
                msg(self, "§cLe démon reste enfermé tant qu'Elizabeth est en vie. (kills : " + Math.min(kills, 3) + "/3)");
                return;
            }
            if (kills < 3) {
                msg(self, "§cIl vous faut 3 kills pour libérer le démon (" + kills + "/3).");
                return;
            }
            demon = true;
            setCamp(Camp.MELIODAS_DEMON);
            self.setMaxHealth(self.getMaxHealth() + 4);
            Util.heal(self, 4);
            msg(self, "§4Vous libérez votre puissance démoniaque. Vous gagnez désormais seul, avec Chandler.");

            GamePlayer chandler = game().findAlive(SolitairesRoles.Chandler.class);
            if (chandler != null) {
                chandler.getRole().setCamp(Camp.MELIODAS_DEMON);
                Player cp = chandler.getPlayer();
                if (cp != null) {
                    msg(cp, "§4Le jeune maître §e" + self.getName() + " §4s'est éveillé ! Vous gagnez désormais avec lui.");
                }
                msg(self, "§4Chandler (§e" + chandler.getName() + "§4) vous rejoint.");
            }
            for (GamePlayer gp : game().getAlivePlayers()) {
                Player p = gp.getPlayer();
                if (p != null && gp.getRole() != null && gp.getRole().getCamp() == Camp.PECHES) {
                    msg(p, "§cL'un des vôtres a cédé au démon... vous avez été trahis.");
                }
            }
            for (Player p : Bukkit.getOnlinePlayers()) {
                Util.sound(p, Sound.ENDERDRAGON_GROWL);
            }
            game().checkWin();
        }
    }

    // ================================================================== DIANE
    public static class Diane extends Role {
        public static final String EARTH_KEY = "sds_earth";
        private static final String[] MODES = {"Mur", "Pilier", "Projectile"};
        private int mode;

        public Diane() {
            super("diane", "Diane", Camp.PECHES, "Création", 240,
                    "Péché de l'Envie, la géante. Elle contrôle la terre.",
                    "Création : Shift + clic droit pour choisir le mode, clic droit pour le lancer.",
                    "Mur : un mur de pierre de 5 x 4 se dresse devant vous pendant 20 s.",
                    "Pilier : un pilier jaillit sous le joueur visé (15 blocs), le projette en l'air et lui inflige 1,5 cœur.",
                    "Projectile : vous lancez un bloc de terre qui explose à l'impact (3 cœurs aux joueurs à 3 blocs).",
                    "Passif : Résistance I permanente.",
                    "Vous connaissez King.");
        }

        @Override
        public boolean isSin() {
            return true;
        }

        @Override
        public void onAssign(Player self) {
            msg(self, "§7Mode de Création : §e" + MODES[mode]);
            tellKnown(self, "King", King.class);
        }

        @Override
        public void onSecond(Player self) {
            Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 60);
        }

        @Override
        public boolean onSneakPower(Player self) {
            mode = (mode + 1) % MODES.length;
            msg(self, "§7Mode de Création : §e" + MODES[mode]);
            self.playSound(self.getLocation(), Sound.CLICK, 1f, 1.2f);
            return true;
        }

        @Override
        public boolean usePower(Player self) {
            switch (mode) {
                case 1:
                    return pillar(self);
                case 2:
                    return projectile(self);
                default:
                    return wall(self);
            }
        }

        private void removeLater(final List<Block> placed, long ticks) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    for (Block b : placed) {
                        if (b.getType() == Material.STONE) {
                            b.setType(Material.AIR);
                        }
                    }
                }
            }.runTaskLater(plugin(), ticks);
        }

        private boolean wall(Player self) {
            Vector dir = self.getLocation().getDirection().setY(0);
            if (dir.lengthSquared() < 0.01) {
                dir = new Vector(0, 0, 1);
            }
            dir.normalize();
            Vector side = new Vector(-dir.getZ(), 0, dir.getX());
            Location base = self.getLocation().add(dir.clone().multiply(3));
            List<Block> placed = new ArrayList<Block>();
            for (int w = -2; w <= 2; w++) {
                for (int h = 0; h < 4; h++) {
                    Block b = base.clone().add(side.clone().multiply(w)).add(0, h, 0).getBlock();
                    if (b.getType() == Material.AIR) {
                        b.setType(Material.STONE);
                        placed.add(b);
                    }
                }
            }
            if (placed.isEmpty()) {
                msg(self, "§cPas de place pour le mur ici.");
                return false;
            }
            Util.sound(self, Sound.ANVIL_LAND);
            removeLater(placed, 400L);
            return true;
        }

        private boolean pillar(Player self) {
            final Player t = targetOrWarn(self, 15);
            if (t == null) {
                return false;
            }
            final Location base = t.getLocation().getBlock().getLocation();
            Util.powerDamage(t, 3, self);
            t.setVelocity(new Vector(0, 1.3, 0));
            new BukkitRunnable() {
                @Override
                public void run() {
                    List<Block> placed = new ArrayList<Block>();
                    for (int h = 0; h < 3; h++) {
                        Block b = base.clone().add(0, h, 0).getBlock();
                        if (b.getType() == Material.AIR) {
                            b.setType(Material.STONE);
                            placed.add(b);
                        }
                    }
                    removeLater(placed, 200L);
                }
            }.runTaskLater(plugin(), 3L);
            t.getWorld().playSound(base, Sound.ANVIL_LAND, 1f, 0.6f);
            msg(t, "§6Un pilier de terre vous projette dans les airs !");
            return true;
        }

        private boolean projectile(final Player self) {
            Location eye = self.getEyeLocation();
            Vector dir = eye.getDirection().normalize();
            final FallingBlock fb = self.getWorld().spawnFallingBlock(eye.clone().add(dir.clone().multiply(1.5)), Material.DIRT, (byte) 0);
            fb.setDropItem(false);
            fb.setVelocity(dir.multiply(1.7).add(new Vector(0, 0.2, 0)));
            fb.setMetadata(EARTH_KEY, new FixedMetadataValue(plugin(), self.getUniqueId().toString()));
            Util.sound(self, Sound.ZOMBIE_WOODBREAK);
            new BukkitRunnable() {
                private int ticks;
                private Location last = fb.getLocation();

                @Override
                public void run() {
                    ticks++;
                    boolean hit = fb.isDead() || fb.isOnGround() || ticks > 60;
                    if (!fb.isDead()) {
                        last = fb.getLocation();
                        for (Player p : Util.nearby(self, 64)) {
                            if (p.getWorld().equals(last.getWorld()) && p.getLocation().add(0, 1, 0).distance(last) < 1.6) {
                                hit = true;
                                break;
                            }
                        }
                    }
                    if (!hit) {
                        return;
                    }
                    cancel();
                    fb.remove();
                    last.getWorld().createExplosion(last.getX(), last.getY(), last.getZ(), 0f, false, false);
                    for (Player p : Util.nearby(self, 64)) {
                        if (p.getWorld().equals(last.getWorld()) && p.getLocation().distance(last) <= 3) {
                            Util.powerDamage(p, 6, self);
                            Vector away = p.getLocation().toVector().subtract(last.toVector()).setY(0);
                            if (away.lengthSquared() > 0.01) {
                                p.setVelocity(away.normalize().multiply(0.8).setY(0.4));
                            }
                        }
                    }
                }
            }.runTaskTimer(plugin(), 1L, 1L);
            return true;
        }
    }

    // ================================================================== BAN
    public static class Ban extends Role {
        private boolean immortalUsed;

        public Ban() {
            super("ban", "Ban", Camp.PECHES, "Snatch", 300,
                    "Péché de l'Avarice, l'immortel.",
                    "Snatch : vole 2 cœurs au joueur visé (10 blocs) et vous soigne d'autant.",
                    "Immortalité : une fois par partie, vous survivez à un coup mortel et revenez à 4 cœurs.");
        }

        @Override
        public boolean isSin() {
            return true;
        }

        @Override
        public boolean usePower(Player self) {
            Player t = targetOrWarn(self, 10);
            if (t == null) {
                return false;
            }
            Util.powerDamage(t, 4, self);
            Util.heal(self, 4);
            Util.effect(t, PotionEffectType.SLOW, 0, 60);
            msg(t, "§cOn vient de vous voler 2 cœurs !");
            Util.sound(self, Sound.ORB_PICKUP);
            return true;
        }

        @Override
        public void onFinalDamage(EntityDamageEvent e, Player self) {
            if (!immortalUsed && self.getHealth() - e.getFinalDamage() <= 0) {
                immortalUsed = true;
                e.setCancelled(true);
                self.setHealth(Math.min(8, self.getMaxHealth()));
                self.setFireTicks(0);
                msg(self, "§aImmortalité ! Vous revenez d'entre les morts. (dernière fois)");
                Util.sound(self, Sound.ZOMBIE_REMEDY);
            }
        }
    }

    // ================================================================== KING
    public static class King extends Role {
        public King() {
            super("king", "King", Camp.PECHES, "Chastiefol", 360,
                    "Péché de la Paresse, roi des Fées.",
                    "Chastiefol : vous volez librement pendant 8 secondes.",
                    "Passif : aucun dégât de chute.",
                    "Vous connaissez Diane.");
        }

        @Override
        public void onAssign(Player self) {
            tellKnown(self, "Diane", Diane.class);
        }

        @Override
        public boolean isSin() {
            return true;
        }

        @Override
        public boolean usePower(final Player self) {
            self.setAllowFlight(true);
            self.setFlying(true);
            Util.sound(self, Sound.BAT_TAKEOFF);
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (self.isOnline() && self.getGameMode() == GameMode.SURVIVAL) {
                        self.setFlying(false);
                        self.setAllowFlight(false);
                        msg(self, "§7Chastiefol se replie.");
                    }
                }
            }.runTaskLater(plugin(), 160L);
            return true;
        }

        @Override
        public void onDamage(EntityDamageEvent e, Player self) {
            if (e.getCause() == EntityDamageEvent.DamageCause.FALL) {
                e.setCancelled(true);
            }
        }
    }

    // ================================================================== GOWTHER
    public static class Gowther extends Role {
        /** Péché appris par son passif (pour ne pas le redonner comme allié). */
        public GamePlayer knownSin;
        public Gowther() {
            super("gowther", "Gowther", Camp.PECHES, "Invasion", 600,
                    "Péché de la Luxure, la poupée.",
                    "Invasion : apprend le rôle du joueur visé (15 blocs) et lui donne Nausée + Cécité 6 s.",
                    "Passif : à la révélation, vous connaissez le pseudo d'un autre Péché (jamais Meliodas).");
        }

        @Override
        public boolean isSin() {
            return true;
        }

        @Override
        public void onAssign(Player self) {
            List<GamePlayer> sins = new ArrayList<GamePlayer>();
            for (GamePlayer gp : game().getAlivePlayers()) {
                // Meliodas exclu : son identité doit rester secrète pour les Péchés
                if (gp != owner && gp.getRole() != null && gp.getRole().isSin() && !(gp.getRole() instanceof Meliodas)) {
                    sins.add(gp);
                }
            }
            if (sins.isEmpty()) {
                msg(self, "§7Aucun autre Péché n'est en jeu.");
            } else {
                GamePlayer gp = sins.get(game().getRandom().nextInt(sins.size()));
                knownSin = gp;
                msg(self, "§e" + gp.getName() + " §fest un Péché Capital.");
            }
        }

        @Override
        public boolean usePower(Player self) {
            Player t = targetOrWarn(self, 15);
            if (t == null) {
                return false;
            }
            Role r = game().get(t).getRole();
            msg(self, "Invasion : §e" + t.getName() + " §fest §6" + r.getApparentName() + " §7(" + r.getApparentCamp().display() + "§7)");
            Util.effect(t, PotionEffectType.CONFUSION, 0, 120);
            Util.effect(t, PotionEffectType.BLINDNESS, 0, 120);
            return true;
        }
    }

    // ================================================================== MERLIN
    public static class Merlin extends Role {
        public Merlin() {
            super("merlin", "Merlin", Camp.PECHES, "Perfect Cube", 720,
                    "Péché de la Gourmandise, la plus grande magicienne.",
                    "Perfect Cube : Résistance V + Lenteur V pendant 8 s (quasi invulnérable, immobile).",
                    "Infinity : les effets de vos pommes dorées (Régénération et Absorption) durent deux fois plus longtemps.",
                    "Arthur vous connaît. Si vous restez 10 min au total à moins de 10 blocs de lui, vous rejoignez sa quête et gagnez avec lui.");
        }

        @Override
        public boolean isSin() {
            return true;
        }

        @Override
        public boolean usePower(Player self) {
            self.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 160, 4), true);
            self.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 160, 4), true);
            Util.sound(self, Sound.ENDERMAN_TELEPORT);
            return true;
        }

        /** Infinity : les effets de la pomme dorée (Régénération, Absorption) durent deux fois plus longtemps. */
        @Override
        public void onConsume(PlayerItemConsumeEvent e, final Player self) {
            ItemStack item = e.getItem();
            if (item == null || item.getType() != Material.GOLDEN_APPLE) {
                return;
            }
            new BukkitRunnable() {
                @Override
                public void run() {
                    for (PotionEffect active : self.getActivePotionEffects()) {
                        PotionEffectType t = active.getType();
                        if (t.equals(PotionEffectType.REGENERATION) || t.equals(PotionEffectType.ABSORPTION)) {
                            self.addPotionEffect(new PotionEffect(t, active.getDuration() * 2, active.getAmplifier()), true);
                        }
                    }
                    msg(self, "§dInfinity : les effets de la pomme dorée durent deux fois plus longtemps.");
                }
            }.runTaskLater(plugin(), 1L);
        }
    }

    // ================================================================== ESCANOR
    public static class Escanor extends Role {
        public Escanor() {
            super("escanor", "Escanor", Camp.PECHES, "The One", 1200,
                    "Péché de l'Orgueil, le lion.",
                    "Sunshine : le jour Force I + Résistance I, la nuit Faiblesse I.",
                    "The One : Force II + Résistance II pendant 60 s. Utilisable uniquement le jour.",
                    "Vous connaissez Merlin.");
        }

        @Override
        public void onAssign(Player self) {
            tellKnown(self, "Merlin", Merlin.class);
        }

        @Override
        public boolean isSin() {
            return true;
        }

        @Override
        public void onSecond(Player self) {
            if (game().isDay()) {
                Util.effect(self, PotionEffectType.INCREASE_DAMAGE, 0, 60);
                Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 60);
            } else {
                Util.effect(self, PotionEffectType.WEAKNESS, 0, 60);
            }
        }

        @Override
        public boolean usePower(Player self) {
            if (!game().isDay()) {
                msg(self, "§cLe soleil est couché : The One attendra le jour.");
                return false;
            }
            Util.effect(self, PotionEffectType.INCREASE_DAMAGE, 1, 1200);
            Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 1, 1200);
            for (Player p : Util.nearby(self, 30)) {
                msg(p, "§6Une chaleur écrasante se dégage de quelqu'un tout près...");
            }
            Util.sound(self, Sound.FIRE_IGNITE);
            return true;
        }
    }

    // ================================================================== ELIZABETH
    public static class Elizabeth extends Role {
        public Elizabeth() {
            super("elizabeth", "Elizabeth", Camp.PECHES, "Lumière de la Déesse", 300,
                    "Princesse de Liones, alliée des Péchés.",
                    "Lumière de la Déesse : soigne 4 cœurs au joueur visé (8 blocs) et 2 cœurs à vous-même.",
                    "Vous connaissez Meliodas. Si vous mourez, il gagne Force I pendant 5 minutes.");
        }

        @Override
        public void onAssign(Player self) {
            tellKnown(self, "Meliodas", Meliodas.class);
        }

        @Override
        public boolean usePower(Player self) {
            Player t = targetOrWarn(self, 8);
            if (t == null) {
                return false;
            }
            Util.heal(t, 8);
            Util.heal(self, 4);
            msg(t, "§eUne lumière divine vous soigne.");
            Util.sound(self, Sound.LEVEL_UP);
            return true;
        }

        @Override
        public void onOwnDeath(Player self, GamePlayer killer) {
            GamePlayer m = game().findAlive(Meliodas.class);
            if (m != null && m.getPlayer() != null) {
                Util.effect(m.getPlayer(), PotionEffectType.INCREASE_DAMAGE, 0, 6000);
                msg(m.getPlayer(), "§cElizabeth est morte... votre colère vous donne Force I pendant 5 minutes.");
                ((Meliodas) m.getRole()).checkReady(m.getPlayer());
            }
        }
    }

    // ================================================================== HAWK
    public static class Hawk extends Role {

        /** Temps minimum entre deux restes mangés. */
        public static final int RESTE_COOLDOWN = 120;
        private static final String PREFIX = "§d✦ Reste : §f";
        private static final java.util.Random RANDOM = new java.util.Random();

        /** Les restes que Hawk trouve : chacun donne un pouvoir quand elle le mange. */
        public enum Reste {
            ROTI(Material.GRILLED_PORK, "Rôti", "Charge du Porc", "Vitesse II pendant 20 s."),
            PATATE(Material.BAKED_POTATO, "Patate au four", "Estomac blindé", "Résistance I pendant 30 s."),
            BISCUIT(Material.COOKIE, "Biscuit", "Remontant", "Régénération II pendant 6 s (environ 3 cœurs)."),
            POISSON(Material.COOKED_FISH, "Poisson grillé", "Flair du Porc", "Indique la direction et la distance du joueur le plus proche (100 blocs)."),
            MELON(Material.MELON, "Tranche de melon", "Saut du Porc", "Saut III et aucun dégât de chute pendant 30 s."),
            PAIN(Material.BREAD, "Pain", "Estomac sans fond", "Absorption I pendant 2 min et barre de faim remplie."),
            AILE(Material.COOKED_CHICKEN, "Aile de démon", "Aile de démon", "Fire Aspect pendant 30 s : chaque coup d'épée enflamme l'adversaire 4 s.");

            public final Material material;
            public final String food, power, effect;

            Reste(Material material, String food, String power, String effect) {
                this.material = material;
                this.food = food;
                this.power = power;
                this.effect = effect;
            }

            public ItemStack item(int amount) {
                ItemStack it = new ItemStack(material, amount);
                org.bukkit.inventory.meta.ItemMeta meta = it.getItemMeta();
                meta.setDisplayName(PREFIX + food);
                List<String> lore = new ArrayList<String>();
                lore.add("§e" + power + " §7: " + effect);
                lore.add("§8Clic droit pour le manger (Hawk seulement).");
                lore.add("§8" + RESTE_COOLDOWN / 60 + " min entre deux restes.");
                meta.setLore(lore);
                it.setItemMeta(meta);
                return it;
            }

            public static Reste of(ItemStack it) {
                if (it == null || !it.hasItemMeta() || !it.getItemMeta().hasDisplayName()) {
                    return null;
                }
                String name = it.getItemMeta().getDisplayName();
                if (!name.startsWith(PREFIX)) {
                    return null;
                }
                for (Reste r : values()) {
                    if (r.material == it.getType() && name.equals(PREFIX + r.food)) {
                        return r;
                    }
                }
                return null;
            }
        }

        private long nextReste;
        private long noFallUntil;
        private long fireUntil;

        public Hawk() {
            super("hawk", "Hawk", Camp.PECHES, null, 0,
                    "Capitaine des Restes, alliée des Péchés.",
                    "À chaque épisode, Hawk trouve un reste au hasard. En le mangeant (clic droit), elle obtient son pouvoir.",
                    "Les restes se cumulent et plusieurs peuvent être mangés dans le même épisode, avec " + RESTE_COOLDOWN / 60 + " min d'attente entre deux.",
                    "Rôti : Vitesse II 20 s. Patate : Résistance I 30 s. Biscuit : Régénération II 6 s.",
                    "Poisson : direction et distance du joueur le plus proche. Melon : Saut III et pas de chute 30 s. Pain : Absorption I 2 min.",
                    "Aile de démon : Fire Aspect 30 s (chaque coup enflamme 4 s).",
                    "Vous connaissez Meliodas et recevez une pomme dorée à chaque épisode.");
        }

        public static boolean isReste(ItemStack it) {
            return Reste.of(it) != null;
        }

        @Override
        public void onAssign(Player self) {
            tellKnown(self, "Meliodas", Meliodas.class);
        }

        @Override
        public void onEpisode(Player self, int episode) {
            self.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE));
            Reste r = Reste.values()[RANDOM.nextInt(Reste.values().length)];
            for (ItemStack left : self.getInventory().addItem(r.item(1)).values()) {
                self.getWorld().dropItem(self.getLocation(), left);
            }
            msg(self, "§6Hawk a trouvé des restes : +1 pomme dorée et §d" + r.food + " §7(" + r.power + ")§f.");
        }

        /** Hawk mange un reste. @return true si le reste a été mangé. */
        public boolean eat(Player self, ItemStack hand) {
            Reste r = Reste.of(hand);
            if (r == null) {
                return false;
            }
            GamePlayer gp = game().get(self);
            if (gp == null || !gp.isAlive()) {
                return false;
            }
            if (!game().isPvp()) {
                self.sendMessage("§cLes restes se mangent à partir de l'activation du PvP.");
                return false;
            }
            long now = System.currentTimeMillis();
            if (gp.getSilencedUntil() > now) {
                self.sendMessage("§5Monspeet vous a réduit au silence. §7Encore " + Util.format((int) ((gp.getSilencedUntil() - now) / 1000L)) + ".");
                return false;
            }
            if (nextReste > now) {
                self.sendMessage("§cHawk digère encore : §f" + Util.format((int) ((nextReste - now) / 1000L)));
                return false;
            }
            if (!apply(self, r)) {
                return false;
            }
            nextReste = now + RESTE_COOLDOWN * 1000L;
            if (hand.getAmount() > 1) {
                hand.setAmount(hand.getAmount() - 1);
            } else {
                self.setItemInHand(null);
            }
            self.updateInventory();
            Util.sound(self, Sound.EAT);
            Util.sound(self, Sound.PIG_IDLE);
            self.sendMessage("§d✦ Hawk mange : §f" + r.food + " §7→ §e" + r.power + "§7. Prochain reste dans " + RESTE_COOLDOWN / 60 + " min.");
            return true;
        }

        private boolean apply(Player self, Reste r) {
            switch (r) {
                case ROTI:
                    Util.effect(self, PotionEffectType.SPEED, 1, 20 * 20);
                    return true;
                case PATATE:
                    Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 30 * 20);
                    return true;
                case BISCUIT:
                    Util.effect(self, PotionEffectType.REGENERATION, 1, 6 * 20);
                    return true;
                case POISSON:
                    return sniff(self);
                case MELON:
                    Util.effect(self, PotionEffectType.JUMP, 2, 30 * 20);
                    noFallUntil = System.currentTimeMillis() + 30000L;
                    return true;
                case AILE:
                    fireUntil = System.currentTimeMillis() + 30000L;
                    Util.sound(self, Sound.GHAST_FIREBALL);
                    return true;
                case PAIN:
                    Util.effect(self, PotionEffectType.ABSORPTION, 0, 120 * 20);
                    self.setFoodLevel(20);
                    self.setSaturation(Math.max(self.getSaturation(), 10f));
                    return true;
                default:
                    return false;
            }
        }

        /** Flair du Porc : direction et distance du joueur vivant le plus proche. */
        private boolean sniff(Player self) {
            Player best = null;
            double bestD = 100 * 100;
            for (GamePlayer o : game().getAlivePlayers()) {
                Player p = o.getPlayer();
                if (p == null || p.equals(self) || !p.getWorld().equals(self.getWorld())) {
                    continue;
                }
                double d = p.getLocation().distanceSquared(self.getLocation());
                if (d < bestD) {
                    bestD = d;
                    best = p;
                }
            }
            if (best == null) {
                self.sendMessage("§7Hawk renifle... aucune odeur à moins de 100 blocs. §8(Le reste n'est pas mangé.)");
                return false;
            }
            double dx = best.getLocation().getX() - self.getLocation().getX();
            double dz = best.getLocation().getZ() - self.getLocation().getZ();
            double deg = Math.toDegrees(Math.atan2(dx, -dz));
            String[] dirs = {"nord", "nord-est", "est", "sud-est", "sud", "sud-ouest", "ouest", "nord-ouest"};
            String dir = dirs[(int) Math.round(((deg % 360) + 360) % 360 / 45.0) % 8];
            msg(self, "§dHawk sent quelqu'un : §f" + (int) Math.sqrt(bestD) + " blocs vers le " + dir + ".");
            return true;
        }

        /** Aile de démon : les coups au corps à corps enflamment comme Fire Aspect I (4 s). */
        @Override
        public void onAttack(EntityDamageByEntityEvent e, Player self, Player victim, boolean melee) {
            if (melee && System.currentTimeMillis() < fireUntil && !e.isCancelled()) {
                victim.setFireTicks(Math.max(victim.getFireTicks(), 80));
            }
        }

        @Override
        public void onDamage(EntityDamageEvent e, Player self) {
            if (e.getCause() == EntityDamageEvent.DamageCause.FALL && System.currentTimeMillis() < noFallUntil) {
                e.setCancelled(true);
            }
        }
    }

    // ================================================================== ELAINE
    public static class Elaine extends Role {
        public Elaine() {
            super("elaine", "Elaine", Camp.PECHES, "Lecture du Cœur", 900,
                    "Sainte de la Fontaine de Jouvence, alliée des Péchés.",
                    "Lecture du Cœur : apprend le camp du joueur visé (15 blocs).",
                    "Vous connaissez Ban et King. Vitesse I permanente.");
        }

        @Override
        public void onAssign(Player self) {
            tellKnown(self, "Ban", Ban.class);
            tellKnown(self, "King", King.class);
        }

        @Override
        public void onSecond(Player self) {
            Util.effect(self, PotionEffectType.SPEED, 0, 60);
        }

        @Override
        public boolean usePower(Player self) {
            Player t = targetOrWarn(self, 15);
            if (t == null) {
                return false;
            }
            Role r = game().get(t).getRole();
            msg(self, "Le cœur de §e" + t.getName() + " §fappartient au camp " + r.getApparentCamp().display());
            return true;
        }
    }
}
