package fr.sds.uhc;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Scénarios activables dans un menu en jeu (/sds scenarios ou bouton du menu /sds config).
 * - Cut Clean : le fer et l'or tombent déjà cuits, la viande des animaux aussi.
 * - Hasty Boys : les pioches et les haches fabriquées sont déjà enchantées Efficacité III et Solidité II.
 * L'état est enregistré dans reglages.yml (scenarios.cut-clean, scenarios.hasty-boys).
 */
public class Scenarios implements Listener {

    public static final int HASTY_EFFICIENCY = 3;
    public static final int HASTY_UNBREAKING = 2;

    public enum Scenario {
        CUT_CLEAN("cut-clean", "Cut Clean", Material.FURNACE,
                "Les minerais de fer et d'or tombent", "directement en lingots (avec l'XP).",
                "La viande des animaux tombe déjà cuite."),
        HASTY_BOYS("hasty-boys", "Hasty Boys", Material.DIAMOND_PICKAXE,
                "Les pioches et les haches fabriquées", "sont déjà enchantées",
                "Efficacité " + roman(HASTY_EFFICIENCY) + " et Solidité " + roman(HASTY_UNBREAKING) + ".");

        final String key, name;
        final Material icon;
        final String[] desc;

        Scenario(String key, String name, Material icon, String... desc) {
            this.key = key;
            this.name = name;
            this.icon = icon;
            this.desc = desc;
        }

        public String path() {
            return "scenarios." + key;
        }
    }

    private static final String TITLE = "§8Scénarios";
    private static final int[] SLOTS = {11, 15};
    private static final int S_BACK = 18, S_CLOSE = 26;

    private final SDSUHC plugin;
    private final Random random = new Random();

    public Scenarios(SDSUHC plugin) {
        this.plugin = plugin;
    }

    private static String roman(int n) {
        String[] r = {"0", "I", "II", "III", "IV", "V"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }

    // ------------------------------------------------------------------ état

    public static boolean isEnabled(SDSUHC plugin, Scenario s) {
        return plugin.getConfig().getBoolean(s.path(), false);
    }

    private boolean on(Scenario s) {
        return isEnabled(plugin, s);
    }

    /** Noms des scénarios actifs, séparés par des virgules (vide si aucun). */
    public static String activeNames(SDSUHC plugin) {
        StringBuilder sb = new StringBuilder();
        for (Scenario s : Scenario.values()) {
            if (isEnabled(plugin, s)) {
                sb.append(sb.length() == 0 ? "" : ", ").append(s.name);
            }
        }
        return sb.toString();
    }

    private void toggle(Scenario s) {
        boolean now = !on(s);
        SettingsMenu.saveOverride(plugin, s.path(), now);
        String msg = "§6§l» Scénario §e" + s.name + (now ? " §aactivé" : " §cdésactivé") + "§6§l.";
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendMessage(msg);
        }
        Bukkit.getConsoleSender().sendMessage(msg);
    }

    // ------------------------------------------------------------------ menu

    private static class Holder implements InventoryHolder {
        private Inventory inv;

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    public void open(Player p) {
        Holder h = new Holder();
        Inventory inv = Bukkit.createInventory(h, 27, TITLE);
        h.inv = inv;
        fill(inv);
        p.openInventory(inv);
    }

    private void fill(Inventory inv) {
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, null);
        }
        Scenario[] all = Scenario.values();
        for (int i = 0; i < all.length && i < SLOTS.length; i++) {
            inv.setItem(SLOTS[i], item(all[i]));
        }
        inv.setItem(S_BACK, button(Material.ARROW, "§7← Réglages de la partie", "§8Retour au menu /sds config"));
        inv.setItem(S_CLOSE, button(Material.BARRIER, "§cFermer"));
    }

    private ItemStack item(Scenario s) {
        boolean enabled = on(s);
        ItemStack it = new ItemStack(s.icon);
        ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§e" + s.name + " : " + (enabled ? "§aActivé" : "§cDésactivé"));
        List<String> lore = new ArrayList<String>();
        for (String d : s.desc) {
            lore.add("§7" + d);
        }
        lore.add("");
        lore.add("§7Clic : " + (enabled ? "désactiver" : "activer"));
        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
        it.setItemMeta(meta);
        if (enabled) {
            it.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        }
        return it;
    }

    private static ItemStack button(Material m, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(new ArrayList<String>(Arrays.asList(lore)));
        it.setItemMeta(meta);
        return it;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof Holder)) {
            return;
        }
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        final Player p = (Player) e.getWhoClicked();
        int slot = e.getRawSlot();
        if (slot == S_CLOSE) {
            p.closeInventory();
            return;
        }
        if (slot == S_BACK) {
            Bukkit.getScheduler().runTask(plugin, new Runnable() {
                @Override
                public void run() {
                    plugin.getSettings().open(p);
                }
            });
            return;
        }
        Scenario[] all = Scenario.values();
        for (int i = 0; i < all.length && i < SLOTS.length; i++) {
            if (slot == SLOTS[i]) {
                if (!p.hasPermission("sds.config") && !p.hasPermission("sds.admin")) {
                    p.sendMessage("§cTu n'as pas la permission de changer les scénarios (sds.config).");
                    return;
                }
                toggle(all[i]);
                p.playSound(p.getLocation(), Sound.CLICK, 1f, 1.4f);
                fill(e.getInventory());
                return;
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof Holder) {
            e.setCancelled(true);
        }
    }

    // ------------------------------------------------------------------ Cut Clean

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        if (!on(Scenario.CUT_CLEAN)) {
            return;
        }
        Player p = e.getPlayer();
        if (p.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        Block b = e.getBlock();
        ItemStack tool = p.getItemInHand();
        Material toolType = tool == null ? Material.AIR : tool.getType();
        Material ingot;
        int xp;
        if (b.getType() == Material.IRON_ORE && (toolType == Material.STONE_PICKAXE
                || toolType == Material.IRON_PICKAXE || toolType == Material.DIAMOND_PICKAXE)) {
            ingot = Material.IRON_INGOT;
            xp = 1;
        } else if (b.getType() == Material.GOLD_ORE && (toolType == Material.IRON_PICKAXE
                || toolType == Material.DIAMOND_PICKAXE)) {
            ingot = Material.GOLD_INGOT;
            xp = 2;
        } else {
            return;
        }
        if (tool.containsEnchantment(Enchantment.SILK_TOUCH)) {
            return; // Toucher de soie : on garde le minerai
        }
        e.setCancelled(true);
        b.setType(Material.AIR);
        Location at = b.getLocation().add(0.5, 0.3, 0.5);
        b.getWorld().dropItemNaturally(at, new ItemStack(ingot));
        ExperienceOrb orb = b.getWorld().spawn(at, ExperienceOrb.class);
        orb.setExperience(xp);
        damageTool(p, tool);
    }

    /** Abîme l'outil comme un minage normal (en respectant Solidité et les armes incassables). */
    private void damageTool(Player p, ItemStack tool) {
        if (tool.getType().getMaxDurability() <= 0) {
            return;
        }
        int unbreaking = tool.getEnchantmentLevel(Enchantment.DURABILITY);
        if (unbreaking > 0 && random.nextInt(unbreaking + 1) != 0) {
            return;
        }
        short next = (short) (tool.getDurability() + 1);
        if (next >= tool.getType().getMaxDurability()) {
            p.setItemInHand(null);
            p.playSound(p.getLocation(), Sound.ITEM_BREAK, 1f, 1f);
        } else {
            tool.setDurability(next);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onAnimalDeath(EntityDeathEvent e) {
        if (!on(Scenario.CUT_CLEAN) || e.getEntity() instanceof Player) {
            return;
        }
        for (ItemStack drop : e.getDrops()) {
            if (drop == null) {
                continue;
            }
            Material cooked = cooked(drop.getType());
            if (cooked != null) {
                drop.setType(cooked);
            }
        }
    }

    private static Material cooked(Material raw) {
        switch (raw) {
            case RAW_BEEF:
                return Material.COOKED_BEEF;
            case PORK:
                return Material.GRILLED_PORK;
            case RAW_CHICKEN:
                return Material.COOKED_CHICKEN;
            case MUTTON:
                return Material.COOKED_MUTTON;
            case RABBIT:
                return Material.COOKED_RABBIT;
            default:
                return null;
        }
    }

    // ------------------------------------------------------------------ Hasty Boys

    @EventHandler(priority = EventPriority.HIGH)
    public void onCraft(PrepareItemCraftEvent e) {
        if (!on(Scenario.HASTY_BOYS)) {
            return;
        }
        ItemStack result = e.getInventory().getResult();
        if (result == null) {
            return;
        }
        String n = result.getType().name();
        if (!n.endsWith("_PICKAXE") && !n.endsWith("_AXE")) {
            return;
        }
        ItemStack enchanted = result.clone();
        enchanted.addUnsafeEnchantment(Enchantment.DIG_SPEED, HASTY_EFFICIENCY);
        enchanted.addUnsafeEnchantment(Enchantment.DURABILITY, HASTY_UNBREAKING);
        e.getInventory().setResult(enchanted);
    }
}
