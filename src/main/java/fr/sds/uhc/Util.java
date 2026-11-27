package fr.sds.uhc;

import fr.sds.uhc.roles.Role;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Util {

    public static final String POWER_PREFIX = "§6✦ Pouvoir : §e";

    private Util() {
    }

    /** L'objet qui déclenche le pouvoir au clic droit (un objet différent par rôle, retexturé par le pack). */
    public static ItemStack powerItem(Role role) {
        ItemStack item = new ItemStack(PowerItems.materialFor(role.getId()));
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(POWER_PREFIX + role.getPowerName());
        meta.setLore(Arrays.asList("§7Clic droit pour utiliser votre pouvoir.", "§7Ou /sds pouvoir"));
        item.setItemMeta(meta);
        return item;
    }

    public static boolean isPowerItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.hasDisplayName() && meta.getDisplayName().startsWith(POWER_PREFIX);
    }

    /** Ajoute un effet sans jamais remplacer un effet plus fort ou plus long. */
    public static void effect(Player p, PotionEffectType type, int amplifier, int ticks) {
        for (PotionEffect current : p.getActivePotionEffects()) {
            if (current.getType().equals(type)) {
                if (current.getAmplifier() > amplifier) {
                    return;
                }
                if (current.getAmplifier() == amplifier && current.getDuration() >= ticks) {
                    return;
                }
            }
        }
        p.addPotionEffect(new PotionEffect(type, ticks, amplifier), true);
    }

    /** Dégâts infligés par un pouvoir : comptent pour le kill, mais ne déclenchent pas les passifs de mêlée. */
    public static void powerDamage(Player target, double amount, Player source) {
        GameManager.setPowerDamage(true);
        try {
            target.setNoDamageTicks(0);
            if (source != null) {
                target.damage(amount, source);
            } else {
                target.damage(amount);
            }
        } finally {
            GameManager.setPowerDamage(false);
        }
    }

    public static void heal(Player p, double amount) {
        p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + amount));
    }

    /** Joueur vivant visé (dans l'axe du regard, ligne de vue dégagée). */
    public static Player target(Player p, double range) {
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        Player best = null;
        double bestDist = Double.MAX_VALUE;
        for (GamePlayer gp : GameManager.get().getAlivePlayers()) {
            Player t = gp.getPlayer();
            if (t == null || t.equals(p) || !t.getWorld().equals(p.getWorld())) {
                continue;
            }
            Vector to = t.getLocation().add(0, 1, 0).toVector().subtract(eye.toVector());
            double dist = to.length();
            if (dist > range) {
                continue;
            }
            double proj = to.dot(dir);
            if (proj <= 0) {
                continue;
            }
            double perp = Math.sqrt(Math.max(0, dist * dist - proj * proj));
            if (perp > 1.3 || !p.hasLineOfSight(t)) {
                continue;
            }
            if (proj < bestDist) {
                bestDist = proj;
                best = t;
            }
        }
        return best;
    }

    /** Joueurs vivants de la partie autour d'un joueur (lui exclu). */
    public static List<Player> nearby(Player center, double radius) {
        List<Player> list = new ArrayList<Player>();
        for (GamePlayer gp : GameManager.get().getAlivePlayers()) {
            Player t = gp.getPlayer();
            if (t == null || t.equals(center) || !t.getWorld().equals(center.getWorld())) {
                continue;
            }
            if (t.getLocation().distance(center.getLocation()) <= radius) {
                list.add(t);
            }
        }
        return list;
    }

    public static void sound(Player p, Sound sound) {
        p.playSound(p.getLocation(), sound, 1f, 1f);
    }

    public static String format(int totalSeconds) {
        if (totalSeconds < 0) {
            totalSeconds = 0;
        }
        int m = totalSeconds / 60;
        int s = totalSeconds % 60;
        return (m < 10 ? "0" : "") + m + ":" + (s < 10 ? "0" : "") + s;
    }
}
