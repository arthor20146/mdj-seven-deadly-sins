package fr.sds.uhc;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menu des réglages de la partie (/sds config) : PvP, rôles, épisodes, bordure, limites de stuff, map.
 * Clic gauche = +, clic droit = -, avec Shift = grand pas. Les choix sont enregistrés dans reglages.yml,
 * qui passe par-dessus config.yml (les commentaires du config.yml sont conservés).
 */
public class SettingsMenu implements Listener {

    private static final String TITLE = "§8Réglages de la partie";
    private static final String FILE = "reglages.yml";
    private static final int S_RESET = 45, S_SCEN = 46, S_COMPO = 47, S_INFO = 49, S_START = 51, S_CLOSE = 53;

    /** Un réglage du config : nombre (min, max, pas, grand pas) ou interrupteur. */
    private static final class Setting {
        final String key, label, unit, desc;
        final Material icon;
        final short data;
        final boolean bool;
        final int def, min, max, step, big;

        Setting(String key, String label, Material icon, int data, int def, int min, int max, int step, int big, String unit, String desc) {
            this.key = key;
            this.label = label;
            this.icon = icon;
            this.data = (short) data;
            this.bool = false;
            this.def = def;
            this.min = min;
            this.max = max;
            this.step = step;
            this.big = big;
            this.unit = unit;
            this.desc = desc;
        }

        Setting(String key, String label, Material icon, int data, boolean def, String desc) {
            this.key = key;
            this.label = label;
            this.icon = icon;
            this.data = (short) data;
            this.bool = true;
            this.def = def ? 1 : 0;
            this.min = 0;
            this.max = 1;
            this.step = 1;
            this.big = 1;
            this.unit = "";
            this.desc = desc;
        }
    }

    /** Emplacement dans le coffre -> réglage. */
    private final Map<Integer, Setting> slots = new LinkedHashMap<Integer, Setting>();
    /** Emplacement -> titre de ligne. */
    private final Map<Integer, ItemStack> headers = new LinkedHashMap<Integer, ItemStack>();

    private final SDSUHC plugin;

    public SettingsMenu(SDSUHC plugin) {
        this.plugin = plugin;

        header(0, Material.WATCH, "§6§lTimer", "§7Quand les choses arrivent dans la partie.");
        put(1, new Setting("pvp-minute", "PvP", Material.DIAMOND_SWORD, 0, 20, 0, 120, 1, 5, " min", "Minute d'activation du PvP et des pouvoirs."));
        put(2, new Setting("roles-minute", "Annonce des rôles", Material.BOOK, 0, 20, 0, 120, 1, 5, " min", "Minute à laquelle chacun reçoit son rôle."));
        put(3, new Setting("episode-minutes", "Durée d'un épisode", Material.COMPASS, 0, 20, 2, 60, 1, 5, " min", "Moitié jour, moitié nuit."));
        put(4, new Setting("invincibility-seconds", "Invincibilité au départ", Material.GOLDEN_APPLE, 0, 30, 0, 300, 5, 30, " s", "Après la téléportation."));
        put(5, new Setting("min-players", "Joueurs minimum", Material.SKULL_ITEM, 3, 2, 1, 100, 1, 5, "", "Pour pouvoir lancer /sds start."));
        put(7, new Setting("alliance-peches-chevaliers", "Alliance Péchés + Chevaliers", Material.EMERALD, 0, true, "S'il ne reste qu'eux : victoire commune si plus des 3/4 acceptent (/sds alliance)."));
        put(6, new Setting("starter-food", "Steaks au départ", Material.COOKED_BEEF, 0, 32, 0, 64, 8, 16, "", "Nourriture donnée à chaque joueur."));

        header(9, Material.IRON_FENCE, "§b§lBordure", "§7Taille totale : 2000 = de -1000 à +1000.");
        put(10, new Setting("border.start-size", "Taille de départ", Material.GRASS, 0, 2000, 200, 6000, 100, 500, " blocs", "Taille de la map au lancement."));
        put(11, new Setting("border.final-size", "Taille finale", Material.DIRT, 0, 200, 50, 1000, 50, 100, " blocs", "Taille quand la bordure a fini de réduire."));
        put(12, new Setting("border.shrink-start-minute", "Début de la réduction", Material.WATCH, 0, 60, 0, 240, 5, 15, " min", "Minute où la bordure commence à bouger."));
        put(13, new Setting("border.shrink-duration-minutes", "Durée de la réduction", Material.FEATHER, 0, 40, 1, 180, 5, 15, " min", "Temps pour passer à la taille finale."));

        header(18, Material.DIAMOND_CHESTPLATE, "§a§lStuff", "§7Limites d'enchantements et d'objets.");
        put(19, new Setting("limits.enabled", "Limites de stuff", Material.ANVIL, 0, true, "Désactivé : aucune limite d'enchantement."));
        put(20, new Setting("limits.sharpness-diamond", "Sharpness (diamant)", Material.DIAMOND_SWORD, 0, 3, 0, 5, 1, 1, "", "Niveau max sur épée / hache en diamant."));
        put(21, new Setting("limits.sharpness-other", "Sharpness (fer et moins)", Material.IRON_SWORD, 0, 3, 0, 5, 1, 1, "", "Niveau max sur les autres épées / haches."));
        put(22, new Setting("limits.protection-diamond", "Protection (diamant)", Material.DIAMOND_CHESTPLATE, 0, 2, 0, 4, 1, 1, "", "Niveau max sur l'armure en diamant."));
        put(23, new Setting("limits.protection-other", "Protection (fer et moins)", Material.IRON_CHESTPLATE, 0, 3, 0, 4, 1, 1, "", "Niveau max sur les autres armures."));
        put(24, new Setting("limits.power", "Power", Material.BOW, 0, 3, 0, 5, 1, 1, "", "Niveau max sur l'arc."));
        put(25, new Setting("limits.punch", "Punch", Material.ARROW, 0, 1, 0, 2, 1, 1, "", "Niveau max sur l'arc."));
        put(28, new Setting("limits.fire-aspect", "Fire Aspect", Material.BLAZE_ROD, 0, 0, 0, 2, 1, 1, "", "0 = interdit."));
        put(29, new Setting("limits.flame", "Flame", Material.FLINT_AND_STEEL, 0, 0, 0, 1, 1, 1, "", "0 = interdit."));
        put(30, new Setting("limits.strength-potions", "Potions de force", Material.BLAZE_POWDER, 0, false, "Désactivé : la poudre de blaze est bloquée à l'alambic."));
        put(31, new Setting("limits.notch-apple", "Pomme de Notch", Material.GOLDEN_APPLE, 1, false, "Désactivé : impossible à fabriquer."));
        put(32, new Setting("unbreakable-weapons", "Armes incassables", Material.OBSIDIAN, 0, true, "Épées, haches et arcs ne s'usent pas."));

        header(36, Material.SAPLING, "§2§lMap", "§7Pris en compte au prochain /sds map create.");
        put(37, new Setting("map.roofed-forest.enabled", "Forêt noire au centre", Material.SAPLING, 5, true, "Roofed forest autour de 0,0."));
        put(38, new Setting("map.roofed-forest.radius", "Rayon de la forêt noire", Material.LOG_2, 1, 300, 50, 1000, 50, 100, " blocs", "Autour de 0,0."));
        put(40, new Setting("nether", "Nether", Material.NETHERRACK, 0, false, "Désactivé : les portails ne s'allument pas et ne téléportent pas."));
        put(39, new Setting("map.avoid-ocean-center", "Pas d'océan au centre", Material.WATER_BUCKET, 0, true, "Relance la graine si le centre est dans l'océan."));
    }

    private void put(int slot, Setting s) {
        slots.put(slot, s);
    }

    private void header(int slot, Material m, String name, String lore) {
        headers.put(slot, button(m, 0, name, lore));
    }

    private static class Holder implements InventoryHolder {
        private Inventory inv;

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    // ------------------------------------------------------------------ données

    /**
     * Applique reglages.yml par-dessus le config chargé. Appelé par SDSUHC.reloadConfig(),
     * donc aussi au /sds start et au /sds reload.
     */
    public static void applyOverrides(SDSUHC plugin, FileConfiguration config) {
        File f = new File(plugin.getDataFolder(), FILE);
        if (!f.exists()) {
            return;
        }
        YamlConfiguration y = YamlConfiguration.loadConfiguration(f);
        for (String key : y.getKeys(true)) {
            if (!y.isConfigurationSection(key)) {
                config.set(key, y.get(key));
            }
        }
    }

    private int value(Setting s) {
        FileConfiguration c = plugin.getConfig();
        return s.bool ? (c.getBoolean(s.key, s.def == 1) ? 1 : 0) : c.getInt(s.key, s.def);
    }

    private void set(Setting s, int v) {
        saveOverride(plugin, s.key, s.bool ? (Object) (v == 1) : (Object) v);
    }

    /** Change une valeur du config en mémoire et l'enregistre dans reglages.yml. */
    public static void saveOverride(SDSUHC plugin, String key, Object val) {
        plugin.getConfig().set(key, val);
        File f = new File(plugin.getDataFolder(), FILE);
        YamlConfiguration y = f.exists() ? YamlConfiguration.loadConfiguration(f) : new YamlConfiguration();
        y.set(key, val);
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            y.save(f);
        } catch (IOException e) {
            plugin.getLogger().warning("Impossible d'enregistrer " + FILE + " : " + e.getMessage());
        }
    }

    /** Supprime reglages.yml : retour aux valeurs du config.yml. */
    public void reset() {
        File f = new File(plugin.getDataFolder(), FILE);
        if (f.exists() && !f.delete()) {
            f.deleteOnExit();
        }
        plugin.reloadConfig();
    }

    // ------------------------------------------------------------------ menu

    public void open(Player p) {
        Holder h = new Holder();
        Inventory inv = Bukkit.createInventory(h, 54, TITLE);
        h.inv = inv;
        fill(inv);
        p.openInventory(inv);
    }

    private void fill(Inventory inv) {
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, null);
        }
        for (Map.Entry<Integer, ItemStack> e : headers.entrySet()) {
            inv.setItem(e.getKey(), e.getValue());
        }
        for (Map.Entry<Integer, Setting> e : slots.entrySet()) {
            inv.setItem(e.getKey(), item(e.getValue()));
        }
        FileConfiguration c = plugin.getConfig();
        boolean playing = GameManager.get().isPlaying();
        inv.setItem(S_RESET, button(Material.REDSTONE_BLOCK, 0, "§cRéglages par défaut", "§7Revient aux valeurs du config.yml."));
        String sc = Scenarios.activeNames(plugin);
        inv.setItem(S_SCEN, button(Material.FURNACE, 0, "§6Scénarios", "§7Cut Clean, Hasty Boys...", sc.isEmpty() ? "§8Aucun scénario actif" : "§aActifs : §f" + sc));
        inv.setItem(S_COMPO, button(Material.NETHER_STAR, 0, "§dComposition", "§7Ouvre le menu des rôles.", "§8(" + plugin.getCompo().getComposition().size() + " rôles choisis)"));
        inv.setItem(S_INFO, button(Material.PAPER, 0, "§fRésumé",
                "§7PvP et pouvoirs : §f" + c.getInt("pvp-minute", 20) + " min",
                "§7Rôles : §f" + c.getInt("roles-minute", 20) + " min",
                "§7Bordure : §f" + c.getInt("border.start-size", 2000) + " §7→ §f" + c.getInt("border.final-size", 200)
                        + " §7de §f" + c.getInt("border.shrink-start-minute", 60) + " §7à §f"
                        + (c.getInt("border.shrink-start-minute", 60) + c.getInt("border.shrink-duration-minutes", 40)) + " min",
                "§7Scénarios : §f" + (sc.isEmpty() ? "aucun" : sc),
                playing ? "§cPartie en cours : réglages verrouillés." : "§aModifiable : la partie n'a pas commencé."));
        inv.setItem(S_START, button(playing ? Material.COAL_BLOCK : Material.EMERALD_BLOCK, 0,
                playing ? "§7Partie en cours" : "§a§lLancer la partie", playing ? "§7Utilise /sds stop pour l'arrêter." : "§7Comme /sds start."));
        inv.setItem(S_CLOSE, button(Material.BARRIER, 0, "§cFermer", "§7Chaque clic est enregistré tout de suite."));
    }

    private ItemStack item(Setting s) {
        int v = value(s);
        ItemStack it = new ItemStack(s.icon, 1, s.data);
        if (!s.bool) {
            it.setAmount(Math.max(1, Math.min(64, v)));
        }
        ItemMeta meta = it.getItemMeta();
        List<String> lore = new ArrayList<String>();
        if (s.bool) {
            meta.setDisplayName("§e" + s.label + " : " + (v == 1 ? "§aActivé" : "§cDésactivé"));
            lore.add("§7" + s.desc);
            lore.add("");
            lore.add("§7Clic : " + (v == 1 ? "désactiver" : "activer"));
        } else {
            meta.setDisplayName("§e" + s.label + " : §f" + v + s.unit);
            lore.add("§7" + s.desc);
            lore.add("§8Entre " + s.min + " et " + s.max + s.unit + ", défaut " + s.def + s.unit);
            lore.add("");
            lore.add("§7Clic gauche : §a+" + s.step + " §7| clic droit : §c-" + s.step);
            if (s.big != s.step) {
                lore.add("§7Shift + clic : §a+" + s.big + " §7/ §c-" + s.big);
            }
        }
        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
        it.setItemMeta(meta);
        if (s.bool && v == 1) {
            it.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        }
        return it;
    }

    private static ItemStack button(Material m, int data, String name, String... lore) {
        ItemStack it = new ItemStack(m, 1, (short) data);
        ItemMeta meta = it.getItemMeta();
        meta.setDisplayName(name);
        List<String> l = new ArrayList<String>();
        for (String s : lore) {
            if (s != null && !s.isEmpty()) {
                l.add(s);
            }
        }
        meta.setLore(l);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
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
        if (slot < 0 || slot >= 54) {
            return;
        }
        if (slot == S_CLOSE) {
            p.closeInventory();
            return;
        }
        if (!p.hasPermission("sds.config") && !p.hasPermission("sds.admin")) {
            p.sendMessage("§cTu n'as pas la permission de modifier les réglages (sds.config).");
            return;
        }
        if (slot == S_SCEN) {
            Bukkit.getScheduler().runTask(plugin, new Runnable() {
                @Override
                public void run() {
                    plugin.getScenarios().open(p);
                }
            });
            return;
        }
        if (slot == S_COMPO) {
            Bukkit.getScheduler().runTask(plugin, new Runnable() {
                @Override
                public void run() {
                    plugin.getCompo().open(p);
                }
            });
            return;
        }
        if (slot == S_START) {
            if (GameManager.get().isPlaying()) {
                return;
            }
            if (!p.hasPermission("sds.start") && !p.hasPermission("sds.admin")) {
                p.sendMessage("§cTu n'as pas la permission de lancer la partie (sds.start).");
                return;
            }
            p.closeInventory();
            GameManager.get().start(p);
            return;
        }
        if (GameManager.get().isPlaying()) {
            p.sendMessage("§cPartie en cours : les réglages seront modifiables après /sds stop.");
            return;
        }
        if (slot == S_RESET) {
            reset();
            p.sendMessage("§aRéglages remis aux valeurs du config.yml.");
        } else if (slots.containsKey(slot)) {
            Setting s = slots.get(slot);
            int cur = value(s);
            int next;
            if (s.bool) {
                next = 1 - cur;
            } else {
                int d = e.isShiftClick() ? s.big : s.step;
                next = Math.max(s.min, Math.min(s.max, e.isRightClick() ? cur - d : cur + d));
            }
            if (next == cur) {
                return;
            }
            set(s, next);
        } else {
            return;
        }
        p.playSound(p.getLocation(), org.bukkit.Sound.CLICK, 1f, 1.4f);
        fill(e.getInventory());
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof Holder) {
            e.setCancelled(true);
        }
    }
}
