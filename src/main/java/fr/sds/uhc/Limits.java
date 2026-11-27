package fr.sds.uhc;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Limites de stuff : niveaux d'enchantement maximum, pièces de diamant interdites,
 * potions de Force et pomme de Notch. Tout se règle dans la section "limits" du config.yml.
 */
public final class Limits {

    private boolean enabled;
    private int sharpnessDiamond;
    private int sharpnessOther;
    private int protectionDiamond;
    private int protectionOther;
    private int power;
    private int punch;
    private int fireAspect;
    private int flame;
    private boolean strengthPotions;
    private boolean notchApple;
    private final Set<Material> forbidden = new HashSet<Material>();

    public void load(FileConfiguration c) {
        enabled = c.getBoolean("limits.enabled", true);
        sharpnessDiamond = c.getInt("limits.sharpness-diamond", 3);
        sharpnessOther = c.getInt("limits.sharpness-other", 3);
        protectionDiamond = c.getInt("limits.protection-diamond", 2);
        protectionOther = c.getInt("limits.protection-other", 3);
        power = c.getInt("limits.power", 3);
        punch = c.getInt("limits.punch", 1);
        fireAspect = c.getInt("limits.fire-aspect", 0);
        flame = c.getInt("limits.flame", 0);
        strengthPotions = c.getBoolean("limits.strength-potions", false);
        notchApple = c.getBoolean("limits.notch-apple", false);
        forbidden.clear();
        for (String name : c.getStringList("limits.forbidden-items")) {
            Material m = Material.matchMaterial(name);
            if (m != null) {
                forbidden.add(m);
            }
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** Niveau maximum d'un enchantement sur un objet (-1 = pas de limite). */
    public int maxLevel(Material type, Enchantment ench) {
        boolean diamond = type != null && type.name().startsWith("DIAMOND_");
        if (ench.equals(Enchantment.DAMAGE_ALL)) {
            return diamond ? sharpnessDiamond : sharpnessOther;
        }
        if (ench.equals(Enchantment.PROTECTION_ENVIRONMENTAL)) {
            return diamond ? protectionDiamond : protectionOther;
        }
        if (ench.equals(Enchantment.ARROW_DAMAGE)) {
            return power;
        }
        if (ench.equals(Enchantment.ARROW_KNOCKBACK)) {
            return punch;
        }
        if (ench.equals(Enchantment.FIRE_ASPECT)) {
            return fireAspect;
        }
        if (ench.equals(Enchantment.ARROW_FIRE)) {
            return flame;
        }
        return -1;
    }

    /** Réduit les enchantements d'une table d'enchantement (modifie la map). */
    public void capTable(Material type, Map<Enchantment, Integer> toAdd) {
        for (Enchantment ench : new HashMap<Enchantment, Integer>(toAdd).keySet()) {
            int max = maxLevel(type, ench);
            if (max == 0) {
                toAdd.remove(ench);
            } else if (max > 0 && toAdd.get(ench) > max) {
                toAdd.put(ench, max);
            }
        }
    }

    /** Vrai si l'objet dépasse une limite. Les livres sont jugés pour une arme ou armure en diamant. */
    public boolean isIllegal(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || SacredTreasures.isTreasure(item)) {
            return false;
        }
        for (Map.Entry<Enchantment, Integer> en : item.getEnchantments().entrySet()) {
            int max = maxLevel(item.getType(), en.getKey());
            if (max >= 0 && en.getValue() > max) {
                return true;
            }
        }
        if (item.getType() == Material.ENCHANTED_BOOK && item.hasItemMeta()) {
            EnchantmentStorageMeta meta = (EnchantmentStorageMeta) item.getItemMeta();
            for (Map.Entry<Enchantment, Integer> en : meta.getStoredEnchants().entrySet()) {
                int max = maxLevel(Material.DIAMOND_SWORD, en.getKey());
                if (en.getKey().equals(Enchantment.PROTECTION_ENVIRONMENTAL)) {
                    max = Math.max(protectionDiamond, protectionOther);
                } else if (en.getKey().equals(Enchantment.DAMAGE_ALL)) {
                    max = Math.max(sharpnessDiamond, sharpnessOther);
                }
                if (max >= 0 && en.getValue() > max) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Ramène l'objet dans les limites. @return true s'il a été modifié. */
    public boolean clean(ItemStack item) {
        if (!isIllegal(item)) {
            return false;
        }
        for (Map.Entry<Enchantment, Integer> en : new HashMap<Enchantment, Integer>(item.getEnchantments()).entrySet()) {
            int max = maxLevel(item.getType(), en.getKey());
            if (max >= 0 && en.getValue() > max) {
                item.removeEnchantment(en.getKey());
                if (max > 0) {
                    item.addUnsafeEnchantment(en.getKey(), max);
                }
            }
        }
        if (item.getType() == Material.ENCHANTED_BOOK && item.hasItemMeta()) {
            EnchantmentStorageMeta meta = (EnchantmentStorageMeta) item.getItemMeta();
            for (Map.Entry<Enchantment, Integer> en : new HashMap<Enchantment, Integer>(meta.getStoredEnchants()).entrySet()) {
                int max = maxLevel(Material.DIAMOND_SWORD, en.getKey());
                if (en.getKey().equals(Enchantment.PROTECTION_ENVIRONMENTAL)) {
                    max = Math.max(protectionDiamond, protectionOther);
                } else if (en.getKey().equals(Enchantment.DAMAGE_ALL)) {
                    max = Math.max(sharpnessDiamond, sharpnessOther);
                }
                if (max >= 0 && en.getValue() > max) {
                    meta.removeStoredEnchant(en.getKey());
                    if (max > 0) {
                        meta.addStoredEnchant(en.getKey(), max, true);
                    }
                }
            }
            item.setItemMeta((ItemMeta) meta);
        }
        return true;
    }

    /** Vérifie tout l'inventaire d'un joueur (coffres, pêche, loot...). */
    public void sweep(Player p) {
        PlayerInventory inv = p.getInventory();
        boolean changed = false;
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (clean(contents[i])) {
                inv.setItem(i, contents[i]);
                changed = true;
            }
        }
        ItemStack[] armor = inv.getArmorContents();
        boolean armorChanged = false;
        for (ItemStack it : armor) {
            if (clean(it)) {
                armorChanged = true;
            }
        }
        if (armorChanged) {
            inv.setArmorContents(armor);
            changed = true;
        }
        if (changed) {
            p.sendMessage("§cUn de vos objets dépassait les limites d'enchantement : il a été réduit.");
        }
    }

    public boolean isForbidden(ItemStack result) {
        if (result == null) {
            return false;
        }
        if (forbidden.contains(result.getType())) {
            return true;
        }
        return !notchApple && result.getType() == Material.GOLDEN_APPLE && result.getDurability() == 1;
    }

    public boolean allowsStrengthPotions() {
        return strengthPotions;
    }

    public String describe() {
        return "§7Limites : épée diamant Tranchant " + sharpnessDiamond + ", autres Tranchant " + sharpnessOther
                + ", armure diamant Protection " + protectionDiamond + ", autres Protection " + protectionOther
                + ", Puissance " + power + ", Frappe " + punch
                + (fireAspect == 0 ? ", pas d'Aura de feu" : "") + (flame == 0 ? ", pas de Flamme" : "") + ".";
    }
}
