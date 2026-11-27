package fr.sds.uhc.roles;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Associe les identifiants du config.yml aux classes de rôles. */
public final class RoleRegistry {

    private static final Map<String, Class<? extends Role>> ROLES = new LinkedHashMap<String, Class<? extends Role>>();

    static {
        // Péchés Capitaux
        register("meliodas", PechesRoles.Meliodas.class);
        register("diane", PechesRoles.Diane.class);
        register("ban", PechesRoles.Ban.class);
        register("king", PechesRoles.King.class);
        register("gowther", PechesRoles.Gowther.class);
        register("merlin", PechesRoles.Merlin.class);
        register("escanor", PechesRoles.Escanor.class);
        register("elizabeth", PechesRoles.Elizabeth.class);
        register("hawk", PechesRoles.Hawk.class);
        register("elaine", PechesRoles.Elaine.class);
        // Dix Commandements
        register("zeldris", CommandementsRoles.Zeldris.class);
        register("estarossa", CommandementsRoles.Estarossa.class);
        register("galand", CommandementsRoles.Galand.class);
        register("monspeet", CommandementsRoles.Monspeet.class);
        register("derieri", CommandementsRoles.Derieri.class);
        register("drole", CommandementsRoles.Drole.class);
        register("gloxinia", CommandementsRoles.Gloxinia.class);
        register("grayroad", CommandementsRoles.Grayroad.class);
        register("fraudrin", CommandementsRoles.Fraudrin.class);
        register("melascula", CommandementsRoles.Melascula.class);
        register("demon_ecarlate", CommandementsRoles.DemonEcarlate.class);
        register("demon_gris", CommandementsRoles.DemonGris.class);
        register("demon_rouge", CommandementsRoles.DemonEcarlate.class); // ancien nom, accepté dans les vieux config.yml
        // Chevaliers Sacrés
        register("bartra", ChevaliersRoles.Bartra.class);
        register("gilthunder", ChevaliersRoles.Gilthunder.class);
        register("howzer", ChevaliersRoles.Howzer.class);
        register("griamore", ChevaliersRoles.Griamore.class);
        register("guila", ChevaliersRoles.Guila.class);
        register("jericho", ChevaliersRoles.Jericho.class);
        register("dreyfus", ChevaliersRoles.Dreyfus.class);
        register("slader", ChevaliersRoles.Slader.class);
        register("chevalier_sacre", ChevaliersRoles.ChevalierSacre.class);
        // Solitaires
        register("arthur", SolitairesRoles.Arthur.class);
        register("hendrickson", SolitairesRoles.Hendrickson.class);
        register("chandler", SolitairesRoles.Chandler.class);
        register("cusack", SolitairesRoles.Cusack.class);
        register("roi_demons", SolitairesRoles.RoiDesDemons.class);
        register("divinite", SolitairesRoles.DiviniteSupreme.class);
    }

    private RoleRegistry() {
    }

    private static void register(String id, Class<? extends Role> type) {
        ROLES.put(id, type);
    }

    public static Role create(String id) {
        if (id == null) {
            return null;
        }
        Class<? extends Role> type = ROLES.get(id.toLowerCase());
        if (type == null) {
            return null;
        }
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Set<String> ids() {
        return Collections.unmodifiableSet(ROLES.keySet());
    }
}
