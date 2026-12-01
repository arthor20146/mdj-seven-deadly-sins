package fr.sds.uhc.roles;

import fr.sds.uhc.Camp;
import fr.sds.uhc.GamePlayer;
import fr.sds.uhc.Util;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

/** Camp des Chevaliers Sacrés de Liones. */
public final class ChevaliersRoles {

    public static final String EXPLOSIVE_KEY = "sds_explosive";

    private ChevaliersRoles() {
    }

    /** Gilthunder, Howzer et Griamore se connaissent. */
    private static void tellFriends(Role self, Player p) {
        if (!(self instanceof Gilthunder)) {
            self.tellKnown(p, "Gilthunder", Gilthunder.class);
        }
        if (!(self instanceof Howzer)) {
            self.tellKnown(p, "Howzer", Howzer.class);
        }
        if (!(self instanceof Griamore)) {
            self.tellKnown(p, "Griamore", Griamore.class);
        }
    }

    // ================================================================== BARTRA
    public static class Bartra extends Role {
        public Bartra() {
            super("bartra", "Bartra", Camp.CHEVALIERS, null, 0,
                    "Roi de Liones, doté du don de clairvoyance.",
                    "Vision : à chaque épisode, vous apprenez le camp d'un joueur vivant au hasard.");
        }

        @Override
        public void onEpisode(Player self, int episode) {
            List<GamePlayer> others = new ArrayList<GamePlayer>();
            for (GamePlayer gp : game().getAlivePlayers()) {
                if (gp != owner && gp.getRole() != null) {
                    others.add(gp);
                }
            }
            if (others.isEmpty()) {
                return;
            }
            GamePlayer gp = others.get(game().getRandom().nextInt(others.size()));
            msg(self, "§bVision : §e" + gp.getName() + " §fappartient au camp " + gp.getRole().getApparentCamp().display());
        }
    }

    // ================================================================== GILTHUNDER
    public static class Gilthunder extends Role {
        public Gilthunder() {
            super("gilthunder", "Gilthunder", Camp.CHEVALIERS, "Thunderbolt", 360,
                    "Chevalier Sacré, l'éclair de Liones.",
                    "Thunderbolt : un éclair frappe le joueur visé (30 blocs) et lui inflige 3 cœurs.",
                    "Vous connaissez Howzer et Griamore.");
        }

        @Override
        public void onAssign(Player self) {
            tellFriends(this, self);
        }

        @Override
        public boolean usePower(Player self) {
            Player t = targetOrWarn(self, 30);
            if (t == null) {
                return false;
            }
            t.getWorld().strikeLightningEffect(t.getLocation());
            Util.powerDamage(t, 6, self);
            return true;
        }
    }

    // ================================================================== HOWZER
    public static class Howzer extends Role {
        public Howzer() {
            super("howzer", "Howzer", Camp.CHEVALIERS, "Tempête", 360,
                    "Chevalier Sacré, maître du vent.",
                    "Tempête : repousse violemment tous les joueurs à 8 blocs et leur inflige 1 cœur.",
                    "Vous connaissez Gilthunder et Griamore.");
        }

        @Override
        public void onAssign(Player self) {
            tellFriends(this, self);
        }

        @Override
        public boolean usePower(Player self) {
            List<Player> targets = Util.nearby(self, 8);
            if (targets.isEmpty()) {
                msg(self, "§cPersonne à repousser.");
                return false;
            }
            for (Player t : targets) {
                Util.powerDamage(t, 2, self);
                Vector v = t.getLocation().toVector().subtract(self.getLocation().toVector()).setY(0);
                if (v.lengthSquared() < 0.01) {
                    v = new Vector(1, 0, 0);
                }
                t.setVelocity(v.normalize().multiply(2.0).setY(0.6));
            }
            Util.sound(self, Sound.ENDERDRAGON_WINGS);
            return true;
        }
    }

    // ================================================================== GRIAMORE
    public static class Griamore extends Role {
        public Griamore() {
            super("griamore", "Griamore", Camp.CHEVALIERS, "Mur", 480,
                    "Chevalier Sacré, protecteur de Veronica.",
                    "Mur : Résistance II pendant 10 s pour vous et tous les joueurs à 5 blocs.",
                    "Vous connaissez Gilthunder et Howzer.");
        }

        @Override
        public void onAssign(Player self) {
            tellFriends(this, self);
        }

        @Override
        public boolean usePower(Player self) {
            Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 1, 200);
            for (Player t : Util.nearby(self, 5)) {
                Util.effect(t, PotionEffectType.DAMAGE_RESISTANCE, 1, 200);
                msg(t, "§9Un mur protecteur vous entoure.");
            }
            Util.sound(self, Sound.ANVIL_USE);
            return true;
        }
    }

    // ================================================================== GUILA
    public static class Guila extends Role {

        public static final String BOW_NAME = "§b✦ §lArc de Guila";
        public static final String ARROW_KEY = "sds_guila_arrow";

        /** Les flèches de l'arc de Guila : clic gauche pour changer, temps de recharge par type. */
        public enum Fleche {
            NORMALE("Normale", "§f", 0, "Flèche classique, sans recharge."),
            EXPLOSION("Explosion", "§6", 90, "Explose à l'impact (sans casser de blocs)."),
            LENTEUR("Lenteur", "§9", 45, "Lenteur II pendant 6 s."),
            POISON("Poison", "§2", 60, "Poison I pendant 6 s."),
            AVEUGLEMENT("Aveuglement", "§8", 60, "Cécité pendant 4 s."),
            RECUL("Recul", "§e", 45, "Repousse très fort le joueur touché.");

            public final String label, color, desc;
            public final int cooldown;

            Fleche(String label, String color, int cooldown, String desc) {
                this.label = label;
                this.color = color;
                this.cooldown = cooldown;
                this.desc = desc;
            }
        }

        private Fleche selected = Fleche.NORMALE;
        private final java.util.Map<Fleche, Long> readyAt = new java.util.EnumMap<Fleche, Long>(Fleche.class);

        public Guila() {
            super("guila", "Guila", Camp.CHEVALIERS, null, 0,
                    "Chevalier Sacré, la plus jeune de la garde.",
                    "Arc de Guila : à l'annonce des rôles, vous recevez un arc à flèches spéciales.",
                    "Clic gauche avec l'arc : flèche suivante (accroupi : précédente). Tirez normalement pour l'utiliser.",
                    "Explosion (1 min 30), Lenteur II 6 s (45 s), Poison I 6 s (1 min), Cécité 4 s (1 min), Recul (45 s).",
                    "Une flèche spéciale en recharge part comme une flèche normale.");
        }

        public static boolean isBow(ItemStack it) {
            return it != null && it.getType() == Material.BOW && it.hasItemMeta() && it.getItemMeta().hasDisplayName()
                    && it.getItemMeta().getDisplayName().startsWith(BOW_NAME);
        }

        @Override
        public void onAssign(Player self) {
            ItemStack bow = new ItemStack(Material.BOW);
            int power = game().getLimits().maxLevel(Material.BOW, org.bukkit.enchantments.Enchantment.ARROW_DAMAGE);
            if (power > 0) {
                bow.addUnsafeEnchantment(org.bukkit.enchantments.Enchantment.ARROW_DAMAGE, power);
            }
            rename(bow);
            for (ItemStack left : self.getInventory().addItem(bow).values()) {
                self.getWorld().dropItem(self.getLocation(), left);
            }
            if (!self.getInventory().contains(Material.ARROW)) {
                self.getInventory().addItem(new ItemStack(Material.ARROW, 16));
            }
            msg(self, "§bVous recevez l'Arc de Guila. §7Clic gauche pour choisir la flèche spéciale.");
            self.sendMessage("§c⚠ Ne renommez pas l'arc à l'enclume, sinon il perd son pouvoir.");
        }

        /** Nom et description de l'arc selon la flèche choisie. */
        private void rename(ItemStack bow) {
            org.bukkit.inventory.meta.ItemMeta meta = bow.getItemMeta();
            meta.setDisplayName(BOW_NAME + " §7[" + selected.color + selected.label + "§7]");
            List<String> lore = new ArrayList<String>();
            for (Fleche f : Fleche.values()) {
                lore.add((f == selected ? "§a▶ " : "§8  ") + f.color + f.label + " §7: " + f.desc
                        + (f.cooldown > 0 ? " §8(" + Util.format(f.cooldown) + ")" : ""));
            }
            lore.add("§8Clic gauche : flèche suivante. Accroupi : précédente.");
            lore.add("§c⚠ Ne pas renommer (enclume) : l'arc perdrait son pouvoir.");
            meta.setLore(lore);
            bow.setItemMeta(meta);
        }

        /** Change de flèche (clic gauche avec l'arc). */
        public void cycle(Player self, ItemStack bow) {
            Fleche[] all = Fleche.values();
            int i = selected.ordinal() + (self.isSneaking() ? all.length - 1 : 1);
            selected = all[i % all.length];
            rename(bow);
            self.updateInventory();
            long left = remaining(selected);
            self.sendMessage("§bFlèche choisie : " + selected.color + selected.label
                    + (left > 0 ? " §c(recharge : " + Util.format((int) (left / 1000L)) + ")" : ""));
            Util.sound(self, Sound.CLICK);
        }

        private long remaining(Fleche f) {
            Long t = readyAt.get(f);
            return t == null ? 0 : Math.max(0, t - System.currentTimeMillis());
        }

        @Override
        public void onShoot(EntityShootBowEvent e, Player self) {
            if (!isBow(e.getBow()) || selected == Fleche.NORMALE) {
                return;
            }
            GamePlayer gp = game().get(self);
            if (gp != null && gp.getSilencedUntil() > System.currentTimeMillis()) {
                self.sendMessage("§5Vous êtes réduit au silence : flèche normale.");
                return;
            }
            long left = remaining(selected);
            if (left > 0) {
                self.sendMessage("§cFlèche " + selected.label + " en recharge (" + Util.format((int) (left / 1000L)) + ") : flèche normale.");
                return;
            }
            readyAt.put(selected, System.currentTimeMillis() + selected.cooldown * 1000L);
            if (selected == Fleche.EXPLOSION) {
                e.getProjectile().setMetadata(EXPLOSIVE_KEY, new FixedMetadataValue(plugin(), true));
            } else {
                e.getProjectile().setMetadata(ARROW_KEY, new FixedMetadataValue(plugin(), selected.name()));
            }
            msg(self, selected.color + "Flèche " + selected.label + " tirée ! §7Prête de nouveau dans " + Util.format(selected.cooldown) + ".");
        }

        /** Effet d'une flèche spéciale sur le joueur touché. */
        public static void applyHit(String type, final Player victim, org.bukkit.entity.Projectile arrow) {
            Fleche f;
            try {
                f = Fleche.valueOf(type);
            } catch (IllegalArgumentException ex) {
                return;
            }
            switch (f) {
                case LENTEUR:
                    Util.effect(victim, PotionEffectType.SLOW, 1, 6 * 20);
                    break;
                case POISON:
                    Util.effect(victim, PotionEffectType.POISON, 0, 6 * 20);
                    break;
                case AVEUGLEMENT:
                    Util.effect(victim, PotionEffectType.BLINDNESS, 0, 4 * 20);
                    break;
                case RECUL:
                    Vector flat = arrow.getVelocity().setY(0);
                    if (flat.lengthSquared() < 0.01) {
                        break; // flèche tirée presque à la verticale : pas de direction
                    }
                    final Vector push = flat.normalize().multiply(2.2).setY(0.55);
                    org.bukkit.Bukkit.getScheduler().runTask(fr.sds.uhc.SDSUHC.get(), new Runnable() {
                        @Override
                        public void run() {
                            victim.setVelocity(push);
                        }
                    });
                    break;
                default:
                    break;
            }
        }
    }

    // ================================================================== JERICHO
    public static class Jericho extends Role {
        private long noFallUntil;

        public Jericho() {
            super("jericho", "Jericho", Camp.CHEVALIERS, "Ruée", 180,
                    "Chevalier Sacré, rapide comme l'éclair.",
                    "Ruée : propulsion vers l'avant.",
                    "Passif : Vitesse I permanente.");
        }

        @Override
        public void onSecond(Player self) {
            Util.effect(self, PotionEffectType.SPEED, 0, 60);
        }

        @Override
        public boolean usePower(Player self) {
            Vector d = self.getLocation().getDirection().multiply(2.2);
            d.setY(Math.max(0.4, d.getY()));
            self.setVelocity(d);
            noFallUntil = System.currentTimeMillis() + 4000L;
            Util.sound(self, Sound.BLAZE_SHOOT);
            return true;
        }

        @Override
        public void onDamage(EntityDamageEvent e, Player self) {
            if (e.getCause() == EntityDamageEvent.DamageCause.FALL && System.currentTimeMillis() < noFallUntil) {
                e.setCancelled(true);
            }
        }
    }

    // ================================================================== DREYFUS
    public static class Dreyfus extends Role {
        private boolean breakReady;

        public Dreyfus() {
            super("dreyfus", "Dreyfus", Camp.CHEVALIERS, "Break", 300,
                    "Grand Maître des Chevaliers Sacrés.",
                    "Break : votre prochain coup fait 2 cœurs de plus et retire l'absorption de la cible.");
        }

        @Override
        public boolean usePower(Player self) {
            breakReady = true;
            msg(self, "§6Votre prochain coup brisera toute défense.");
            return true;
        }

        @Override
        public void onAttack(EntityDamageByEntityEvent e, Player self, Player victim, boolean melee) {
            if (melee && breakReady) {
                breakReady = false;
                e.setDamage(e.getDamage() + 4);
                victim.removePotionEffect(PotionEffectType.ABSORPTION);
                Util.sound(self, Sound.ZOMBIE_WOODBREAK);
            }
        }
    }

    // ================================================================== SLADER
    public static class Slader extends Role {
        public Slader() {
            super("slader", "Slader", Camp.CHEVALIERS, "Dimension Sombre", 480,
                    "Chevalier Sacré, ancien de la garde de Zaratras.",
                    "Dimension Sombre : Cécité 6 s + Lenteur I sur le joueur visé (15 blocs).");
        }

        @Override
        public boolean usePower(Player self) {
            Player t = targetOrWarn(self, 15);
            if (t == null) {
                return false;
            }
            Util.effect(t, PotionEffectType.BLINDNESS, 0, 120);
            Util.effect(t, PotionEffectType.SLOW, 0, 120);
            msg(t, "§8Vous êtes plongé dans une dimension sombre...");
            return true;
        }
    }

    // ================================================================== CHEVALIER SACRÉ (simple villageois, répétable)
    public static class ChevalierSacre extends Role {
        public ChevalierSacre() {
            super("chevalier_sacre", "Chevalier Sacré", Camp.CHEVALIERS, null, 0,
                    "Simple chevalier de Liones, sans pouvoir.",
                    "Votre seule arme : votre épée et la confiance de votre camp.");
        }
    }
}
