package fr.sds.uhc;

import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;

/**
 * Chaque pouvoir utilise un objet vanilla différent et très rare en UHC.
 * Le resource pack SDS retexture ces objets : chaque pouvoir a donc sa propre
 * icône, sans OptiFine. Sans le pack, l'objet garde son apparence vanilla.
 */
public final class PowerItems {

    private static final Map<String, Material> ITEMS = new HashMap<String, Material>();

    static {
        // Péchés Capitaux : les 12 disques
        ITEMS.put("meliodas", Material.GOLD_RECORD);        // record_13
        ITEMS.put("diane", Material.GREEN_RECORD);          // record_cat
        ITEMS.put("ban", Material.RECORD_3);                // record_blocks
        ITEMS.put("king", Material.RECORD_4);               // record_chirp
        ITEMS.put("gowther", Material.RECORD_5);            // record_far
        ITEMS.put("merlin", Material.RECORD_6);             // record_mall
        ITEMS.put("escanor", Material.RECORD_7);            // record_mellohi
        ITEMS.put("elizabeth", Material.RECORD_8);          // record_stal
        ITEMS.put("hawk", Material.RECORD_9);               // record_strad
        ITEMS.put("elaine", Material.RECORD_10);            // record_ward
        // Dix Commandements
        ITEMS.put("zeldris", Material.RECORD_11);           // record_11
        ITEMS.put("estarossa", Material.RECORD_12);         // record_wait
        ITEMS.put("galand", Material.STORAGE_MINECART);     // chest_minecart
        ITEMS.put("monspeet", Material.POWERED_MINECART);   // furnace_minecart
        ITEMS.put("derieri", Material.HOPPER_MINECART);     // hopper_minecart
        ITEMS.put("drole", Material.EXPLOSIVE_MINECART);    // tnt_minecart
        ITEMS.put("gloxinia", Material.COMMAND_MINECART);   // command_block_minecart
        ITEMS.put("grayroad", Material.IRON_BARDING);       // iron_horse_armor
        ITEMS.put("fraudrin", Material.GOLD_BARDING);       // golden_horse_armor
        ITEMS.put("melascula", Material.DIAMOND_BARDING);   // diamond_horse_armor
        ITEMS.put("demon_ecarlate", Material.CLAY_BRICK);   // brick
        ITEMS.put("demon_gris", Material.EMPTY_MAP);        // map
        // Chevaliers Sacrés
        ITEMS.put("gilthunder", Material.NAME_TAG);         // name_tag
        ITEMS.put("howzer", Material.LEASH);                // lead
        ITEMS.put("griamore", Material.FIREWORK_CHARGE);    // firework_charge
        ITEMS.put("guila", Material.PRISMARINE_SHARD);      // prismarine_shard
        ITEMS.put("jericho", Material.PRISMARINE_CRYSTALS); // prismarine_crystals
        ITEMS.put("dreyfus", Material.RABBIT_HIDE);         // rabbit_hide
        ITEMS.put("slader", Material.ARMOR_STAND);          // armor_stand
        // Solitaires
        ITEMS.put("arthur", Material.NETHER_STAR);          // nether_star
        ITEMS.put("hendrickson", Material.CARROT_STICK);    // carrot_on_a_stick
        ITEMS.put("chandler", Material.SADDLE);             // saddle
        ITEMS.put("cusack", Material.FIREWORK);             // fireworks
        ITEMS.put("roi_demons", Material.NETHER_BRICK_ITEM);// netherbrick
        ITEMS.put("divinite", Material.WATCH);              // clock
    }

    private PowerItems() {
    }

    public static Material materialFor(String roleId) {
        Material m = ITEMS.get(roleId);
        return m == null ? Material.NETHER_STAR : m;
    }
}
