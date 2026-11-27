package fr.sds.uhc;

import fr.sds.uhc.roles.Role;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Trésors Sacrés : seuls certains rôles en possèdent un (les 7 Péchés et Arthur).
 * Chaque arme est un objet vanilla quasi inutile en UHC, retexturé par le pack.
 * Les dégâts sont fixés par le plugin (coups critiques conservés).
 */
public final class SacredTreasures {

    public static final String PREFIX = "§b✦ ";
    public static final String HERRITT_ARROW = "sds_herritt";
    public static final String CLONE = "sds_clone";
    public static final double CLONE_DAMAGE = 3;
    private static final int CLONE_TICKS = 300;
    private static final long CLONE_COOLDOWN = 120000L;
    public static final double HERRITT_ARROW_DAMAGE = 8;

    public enum Treasure {
        LOSTVAYNE("meliodas", "Lostvayne", Material.GOLD_SWORD, 5, 12,
                "Épée sacrée de Meliodas.", "Clic droit : invoque 2 clones de Meliodas pendant 15 s (recharge 2 min)."),
        GIDEON("diane", "Gideon", Material.GOLD_AXE, 4, 12,
                "Marteau de guerre sacré de Diane.", "Recul II."),
        COURECHOUSE("ban", "Courechouse", Material.GOLD_HOE, 1, 11,
                "Bâton articulé sacré de Ban.", "25 % de chances de voler un demi-cœur."),
        CHASTIEFOL("king", "Chastiefol", Material.WOOD_HOE, 1, 11,
                "Lance sacrée de King.", "25 % de chances de ralentir la cible 2 s."),
        HERRITT("gowther", "Herritt", Material.STONE_HOE, 1, 8,
                "Arc double sacré de Gowther.", "Clic droit : flèche de lumière (4 cœurs, sans flèche, 1,5 s de recharge)."),
        ALDAN("merlin", "Aldan", Material.IRON_HOE, 1, 10,
                "Orbe sacré de Merlin.", "20 % de chances d'aveugler la cible 2 s."),
        RHITTA("escanor", "Rhitta", Material.DIAMOND_HOE, 1, 13,
                "Hache divine d'Escanor.", "Le jour : enflamme la cible. La nuit : dégâts réduits."),
        EXCALIBUR("arthur", "Excalibur", Material.GOLD_SPADE, 2, 12,
                "Épée sacrée du roi de Camelot.", "Chaque kill donne Régénération II pendant 5 s.");

        private final String roleId;
        private final String name;
        private final Material material;
        private final double vanillaDamage;
        private final double damage;
        private final String[] lore;

        Treasure(String roleId, String name, Material material, double vanillaDamage, double damage, String... lore) {
            this.roleId = roleId;
            this.name = name;
            this.material = material;
            this.vanillaDamage = vanillaDamage;
            this.damage = damage;
            this.lore = lore;
        }

        public String getName() {
            return name;
        }

        public Material getMaterial() {
            return material;
        }
    }

    private static final Map<UUID, Long> herrittCooldown = new HashMap<UUID, Long>();
    private static final Map<UUID, Long> cloneCooldown = new HashMap<UUID, Long>();
    private static final Map<UUID, Long> cloneMessage = new HashMap<UUID, Long>();

    private SacredTreasures() {
    }

    public static Treasure forRole(Role role) {
        for (Treasure t : Treasure.values()) {
            if (t.roleId.equals(role.getId())) {
                return t;
            }
        }
        return null;
    }

    public static ItemStack create(Treasure t) {
        ItemStack item = new ItemStack(t.material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(PREFIX + "§l" + t.name);
        meta.setLore(Arrays.asList("§7" + t.lore[0], "§e" + t.lore[1], "§8Trésor Sacré - incassable, lié à son porteur"));
        item.setItemMeta(meta);
        if (t == Treasure.GIDEON) {
            item.addUnsafeEnchantment(Enchantment.KNOCKBACK, 2);
        }
        return item;
    }

    public static Treasure of(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) {
            return null;
        }
        String dn = item.getItemMeta().getDisplayName();
        if (!dn.startsWith(PREFIX)) {
            return null;
        }
        for (Treasure t : Treasure.values()) {
            if (t.material == item.getType() && dn.equals(PREFIX + "§l" + t.name)) {
                return t;
            }
        }
        return null;
    }

    public static boolean isTreasure(ItemStack item) {
        return of(item) != null;
    }

    /** Un objet de la même matière qu'un Trésor (pour bloquer leur craft pendant la partie). */
    public static boolean isTreasureMaterial(Material m) {
        for (Treasure t : Treasure.values()) {
            if (t.material == m) {
                return true;
            }
        }
        return false;
    }

    /** Donne son Trésor au joueur s'il en a un. */
    public static void give(Player p, Role role) {
        Treasure t = forRole(role);
        if (t == null) {
            return;
        }
        Map<Integer, ItemStack> left = p.getInventory().addItem(create(t));
        for (ItemStack it : left.values()) {
            p.getWorld().dropItem(p.getLocation(), it);
        }
        p.sendMessage("§b✦ Vous recevez votre Trésor Sacré : §l" + t.name);
    }

    /** Le Trésor ne marche qu'entre les mains de son porteur légitime. */
    private static boolean isOwner(Player p, Treasure t) {
        GamePlayer gp = GameManager.get().get(p);
        return gp != null && gp.getRole() != null && t.roleId.equals(gp.getRole().getId());
    }

    /** Appelé sur un coup de mêlée : ajuste les dégâts et applique l'effet de l'arme. */
    public static void onMelee(EntityDamageByEntityEvent e, Player attacker, Player victim) {
        Treasure t = of(attacker.getItemInHand());
        if (t == null || !isOwner(attacker, t)) {
            return;
        }
        double target = t.damage;
        if (t == Treasure.RHITTA && !GameManager.get().isDay()) {
            target = 9;
        }
        e.setDamage(e.getDamage() * target / t.vanillaDamage);

        java.util.Random r = GameManager.get().getRandom();
        switch (t) {
            case COURECHOUSE:
                if (r.nextDouble() < 0.25) {
                    Util.heal(attacker, 1);
                }
                break;
            case CHASTIEFOL:
                if (r.nextDouble() < 0.25) {
                    Util.effect(victim, PotionEffectType.SLOW, 0, 40);
                }
                break;
            case ALDAN:
                if (r.nextDouble() < 0.2) {
                    Util.effect(victim, PotionEffectType.BLINDNESS, 0, 40);
                }
                break;
            case RHITTA:
                if (GameManager.get().isDay()) {
                    victim.setFireTicks(60);
                }
                break;
            default:
                break;
        }
    }

    /** Excalibur : régénération au kill. */
    public static void onKill(Player killer) {
        Treasure t = of(killer.getItemInHand());
        if (t == Treasure.EXCALIBUR && isOwner(killer, t)) {
            Util.effect(killer, PotionEffectType.REGENERATION, 1, 100);
        }
    }

    /** Herritt : clic droit pour tirer. @return true si l'action a été gérée. */
    public static boolean onRightClick(Player p, ItemStack item) {
        Treasure t = of(item);
        if (t == null) {
            return false;
        }
        if (t == Treasure.LOSTVAYNE) {
            if (isOwner(p, t) && GameManager.get().isPvp()) {
                long now = System.currentTimeMillis();
                Long next = cloneCooldown.get(p.getUniqueId());
                if (next != null && next > now) {
                    Long said = cloneMessage.get(p.getUniqueId());
                    if (said == null || now - said > 3000L) {
                        cloneMessage.put(p.getUniqueId(), now);
                        p.sendMessage("§cClones de Lostvayne en recharge : §f" + Util.format((int) ((next - now) / 1000L)));
                    }
                } else {
                    cloneCooldown.put(p.getUniqueId(), now + CLONE_COOLDOWN);
                    spawnClones(p);
                }
            }
            return false;
        }
        if (t == Treasure.HERRITT && isOwner(p, t) && GameManager.get().isPvp()) {
            long now = System.currentTimeMillis();
            Long next = herrittCooldown.get(p.getUniqueId());
            if (next == null || next <= now) {
                herrittCooldown.put(p.getUniqueId(), now + 1500L);
                Arrow arrow = p.launchProjectile(Arrow.class);
                arrow.setVelocity(p.getLocation().getDirection().multiply(2.6));
                arrow.setMetadata(HERRITT_ARROW, new FixedMetadataValue(SDSUHC.get(), true));
                p.playSound(p.getLocation(), Sound.SHOOT_ARROW, 1f, 1.4f);
            }
        }
        return true; // les houes ne labourent pas
    }

    // ------------------------------------------------------------------ clones de Lostvayne

    private static void spawnClones(Player p) {
        final java.util.List<Zombie> clones = new java.util.ArrayList<Zombie>();
        Player target = nearestEnemy(p, 16);
        for (int i = 0; i < 2; i++) {
            double a = Math.PI * i + GameManager.get().getRandom().nextDouble();
            Location l = p.getLocation().add(Math.cos(a) * 1.5, 0, Math.sin(a) * 1.5);
            Zombie z = p.getWorld().spawn(l, Zombie.class);
            z.setBaby(false);
            z.setVillager(false);
            z.setCustomName("§f" + p.getName());
            z.setCustomNameVisible(true);
            z.setMaxHealth(10);
            z.setHealth(10);
            z.setCanPickupItems(false);
            z.setRemoveWhenFarAway(false);
            ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
            SkullMeta sm = (SkullMeta) head.getItemMeta();
            sm.setOwner(p.getName());
            head.setItemMeta(sm);
            EntityEquipment eq = z.getEquipment();
            eq.setHelmet(head);
            eq.setItemInHand(create(Treasure.LOSTVAYNE)); // nommée : le pack CIT lui donne la texture de Lostvayne
            eq.setHelmetDropChance(0f);
            eq.setItemInHandDropChance(0f);
            z.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, CLONE_TICKS, 1), true);
            z.setMetadata(CLONE, new FixedMetadataValue(SDSUHC.get(), p.getUniqueId().toString()));
            if (target != null) {
                z.setTarget(target);
            }
            clones.add(z);
        }
        p.playSound(p.getLocation(), Sound.ENDERMAN_TELEPORT, 1f, 1.6f);
        p.sendMessage("§6✦ Lostvayne : 2 clones pendant 15 secondes.");
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Zombie z : clones) {
                    if (!z.isDead()) {
                        z.remove();
                    }
                }
            }
        }.runTaskLater(SDSUHC.get(), CLONE_TICKS);
    }

    private static Player nearestEnemy(Player p, double radius) {
        Player best = null;
        double bestD = radius;
        for (Player t : Util.nearby(p, radius)) {
            double d = t.getLocation().distance(p.getLocation());
            if (d < bestD) {
                bestD = d;
                best = t;
            }
        }
        return best;
    }

    /** UUID du joueur qui a invoqué ce clone, ou null si ce n'est pas un clone. */
    public static String cloneOwner(org.bukkit.entity.Entity e) {
        if (e == null || !e.hasMetadata(CLONE) || e.getMetadata(CLONE).isEmpty()) {
            return null;
        }
        return e.getMetadata(CLONE).get(0).asString();
    }
}
