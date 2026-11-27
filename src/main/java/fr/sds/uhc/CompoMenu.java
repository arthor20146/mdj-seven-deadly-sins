package fr.sds.uhc;

import fr.sds.uhc.roles.Role;
import fr.sds.uhc.roles.RoleRegistry;
import org.bukkit.Bukkit;
import org.bukkit.Material;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Choix de la composition en jeu : un coffre avec un objet par rôle.
 * Clic gauche = ajouter, clic droit = retirer. Enregistré dans composition.yml.
 */
public class CompoMenu implements Listener {

    /** Ordre équilibré par défaut (le plugin prend les N premiers rôles). */
    public static final List<String> DEFAULT_ORDER = Arrays.asList(
            "meliodas", "zeldris", "gilthunder", "escanor", "estarossa", "howzer", "ban", "galand", "bartra", "arthur",
            "diane", "melascula", "griamore", "king", "derieri", "guila", "elizabeth", "monspeet", "jericho", "hendrickson",
            "gowther", "drole", "dreyfus", "roi_demons", "merlin", "gloxinia", "chevalier_sacre", "divinite", "hawk", "fraudrin",
            "slader", "chandler", "elaine", "grayroad", "chevalier_sacre", "cusack", "demon_gris");
    private static final List<String> REPEATABLE = Arrays.asList("chevalier_sacre", "demon_ecarlate");
    private static final int MAX_REPEAT = 10;
    private static final String TITLE = "§8Composition SDS";
    private static final int S_CLEAR = 45, S_DEFAULT = 46, S_INFO = 49, S_FIT = 52, S_CLOSE = 53;

    private final SDSUHC plugin;
    private final File file;
    private List<String> custom;

    public CompoMenu(SDSUHC plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "composition.yml");
        load();
    }

    private static class Holder implements InventoryHolder {
        private Inventory inv;

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    // ------------------------------------------------------------------ données

    public void load() {
        custom = null;
        if (file.exists()) {
            YamlConfiguration y = YamlConfiguration.loadConfiguration(file);
            if (y.contains("composition")) {
                custom = new ArrayList<String>(y.getStringList("composition"));
            }
        }
    }

    /** Liste utilisée pour la partie : celle du menu si elle existe, sinon celle du config.yml. */
    public List<String> getComposition() {
        if (custom != null) {
            return custom;
        }
        List<String> fromConfig = plugin.getConfig().getStringList("composition");
        return fromConfig.isEmpty() ? DEFAULT_ORDER : fromConfig;
    }

    private void save(List<String> list) {
        custom = list;
        YamlConfiguration y = new YamlConfiguration();
        y.set("composition", list);
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            y.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Impossible d'enregistrer composition.yml : " + e.getMessage());
        }
    }

    /** Revient à la composition du config.yml (supprime composition.yml). */
    public void reset() {
        custom = null;
        if (file.exists() && !file.delete()) {
            file.deleteOnExit();
        }
    }

    private Map<String, Integer> counts() {
        Map<String, Integer> c = new HashMap<String, Integer>();
        for (String id : getComposition()) {
            String k = id.equals("demon_rouge") ? "demon_ecarlate" : id;
            c.put(k, c.containsKey(k) ? c.get(k) + 1 : 1);
        }
        return c;
    }

    /** Reconstruit la liste dans l'ordre équilibré, puis les rôles en plus. */
    private List<String> build(Map<String, Integer> c) {
        List<String> out = new ArrayList<String>();
        Map<String, Integer> used = new HashMap<String, Integer>();
        for (String id : DEFAULT_ORDER) {
            int want = c.containsKey(id) ? c.get(id) : 0;
            int u = used.containsKey(id) ? used.get(id) : 0;
            if (u < want) {
                out.add(id);
                used.put(id, u + 1);
            }
        }
        for (String id : allIds()) {
            int want = c.containsKey(id) ? c.get(id) : 0;
            int u = used.containsKey(id) ? used.get(id) : 0;
            for (int i = u; i < want; i++) {
                out.add(id);
            }
        }
        return out;
    }

    private static List<String> allIds() {
        List<String> ids = new ArrayList<String>();
        for (String id : RoleRegistry.ids()) {
            if (!id.equals("demon_rouge")) {
                ids.add(id);
            }
        }
        return ids;
    }

    /** Résumé texte : nombre de rôles par camp. */
    public String summary() {
        Map<Camp, Integer> byCamp = new LinkedHashMap<Camp, Integer>();
        for (Camp c : Camp.values()) {
            byCamp.put(c, 0);
        }
        for (String id : getComposition()) {
            Role r = RoleRegistry.create(id);
            if (r != null) {
                byCamp.put(r.getBaseCamp(), byCamp.get(r.getBaseCamp()) + 1);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Camp, Integer> e : byCamp.entrySet()) {
            if (e.getValue() > 0) {
                sb.append(sb.length() == 0 ? "" : "§7, ").append(e.getKey().display()).append(" §f").append(e.getValue());
            }
        }
        return sb.toString();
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
        Map<String, Integer> c = counts();
        List<String> ids = allIds();
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, null);
        }
        for (int i = 0; i < ids.size() && i < 45; i++) {
            inv.setItem(i, roleItem(ids.get(i), c.containsKey(ids.get(i)) ? c.get(ids.get(i)) : 0));
        }
        int total = getComposition().size();
        int online = Bukkit.getOnlinePlayers().size();
        inv.setItem(S_CLEAR, button(Material.REDSTONE_BLOCK, "§cTout retirer", "§7Vide la composition."));
        inv.setItem(S_DEFAULT, button(Material.GOLD_BLOCK, "§6Composition par défaut", "§7Revient à la liste du config.yml."));
        inv.setItem(S_INFO, button(Material.PAPER, "§f" + total + " rôles §7pour §f" + online + " joueurs",
                "§7" + summary(),
                total < online ? "§eIl manque " + (online - total) + " rôles : des Chevaliers Sacrés et" : (total > online ? "§eSeuls les " + online + " premiers rôles seront joués." : "§aParfait : un rôle par joueur."),
                total < online ? "§edes Démons Écarlates compléteront." : ""));
        inv.setItem(S_FIT, button(Material.DIAMOND, "§bAdapter aux joueurs connectés", "§7Prend les " + online + " premiers rôles", "§7de l'ordre équilibré par défaut."));
        inv.setItem(S_CLOSE, button(Material.EMERALD_BLOCK, "§aEnregistré", "§7Chaque clic est enregistré tout de suite.", "§7Clic pour fermer."));
    }

    private ItemStack roleItem(String id, int count) {
        Role r = RoleRegistry.create(id);
        Material m;
        if (r.hasPower()) {
            m = PowerItems.materialFor(id);
        } else if (id.equals("bartra")) {
            m = Material.GOLD_HELMET;
        } else {
            m = Material.IRON_SWORD;
        }
        ItemStack it = new ItemStack(m, Math.max(1, count));
        ItemMeta meta = it.getItemMeta();
        boolean on = count > 0;
        meta.setDisplayName((on ? "§a✔ " : "§7✘ ") + r.getBaseCamp().getColor() + r.getName() + (REPEATABLE.contains(id) && on ? " §fx" + count : ""));
        List<String> lore = new ArrayList<String>();
        lore.add(r.getBaseCamp().display());
        if (r.hasPower()) {
            lore.add("§7Pouvoir : §e" + r.getPowerName());
        }
        lore.add("");
        lore.add(on ? "§aDans la composition" : "§8Pas dans la composition");
        lore.add(REPEATABLE.contains(id) ? "§7Clic gauche +1, clic droit -1 (max " + MAX_REPEAT + ")" : "§7Clic gauche : ajouter, clic droit : retirer");
        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
        it.setItemMeta(meta);
        if (on) {
            it.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        }
        return it;
    }

    private static ItemStack button(Material m, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        meta.setDisplayName(name);
        List<String> l = new ArrayList<String>();
        for (String s : lore) {
            if (s != null && !s.isEmpty()) {
                l.add(s);
            }
        }
        meta.setLore(l);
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
        Player p = (Player) e.getWhoClicked();
        int slot = e.getRawSlot();
        if (slot < 0 || slot >= 54) {
            return;
        }
        if (!p.hasPermission("sds.compo")) {
            p.sendMessage("§cTu n'as pas la permission de modifier la composition.");
            return;
        }
        if (GameManager.get().isPlaying() && GameManager.get().isRolesGiven()) {
            p.sendMessage("§cLes rôles sont déjà distribués : la composition sera prise en compte à la prochaine partie.");
        }
        if (slot == S_CLOSE) {
            p.closeInventory();
            return;
        }
        Map<String, Integer> c = counts();
        List<String> ids = allIds();
        if (slot == S_CLEAR) {
            save(new ArrayList<String>());
        } else if (slot == S_DEFAULT) {
            reset();
        } else if (slot == S_FIT) {
            int n = Bukkit.getOnlinePlayers().size();
            save(new ArrayList<String>(DEFAULT_ORDER.subList(0, Math.min(n, DEFAULT_ORDER.size()))));
        } else if (slot < ids.size()) {
            String id = ids.get(slot);
            int cur = c.containsKey(id) ? c.get(id) : 0;
            int max = REPEATABLE.contains(id) ? MAX_REPEAT : 1;
            int next = e.isRightClick() ? Math.max(0, cur - 1) : Math.min(max, cur + 1);
            if (next == cur) {
                return;
            }
            c.put(id, next);
            save(build(c));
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
