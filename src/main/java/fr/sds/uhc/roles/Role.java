package fr.sds.uhc.roles;

import fr.sds.uhc.Camp;
import fr.sds.uhc.GameManager;
import fr.sds.uhc.GamePlayer;
import fr.sds.uhc.SDSUHC;
import fr.sds.uhc.Util;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Base de tous les personnages. Chaque rôle surcharge seulement les méthodes dont il a besoin.
 */
public abstract class Role {

    private final String id;
    private final String name;
    private final Camp baseCamp;
    private final String powerName;
    private final int cooldownSeconds;
    private final String[] description;
    private Camp camp;
    protected GamePlayer owner;

    protected Role(String id, String name, Camp camp, String powerName, int cooldownSeconds, String... description) {
        this.id = id;
        this.name = name;
        this.baseCamp = camp;
        this.camp = camp;
        this.powerName = powerName;
        this.cooldownSeconds = cooldownSeconds;
        this.description = description;
    }

    // ------------------------------------------------------------------ identité

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /** Camp actuel (peut changer : Meliodas, Chandler). */
    public Camp getCamp() {
        return camp;
    }

    public void setCamp(Camp camp) {
        this.camp = camp;
    }

    /** Camp de départ, affiché dans la composition. */
    public Camp getBaseCamp() {
        return baseCamp;
    }

    public String getPowerName() {
        return powerName;
    }

    public int getCooldownSeconds() {
        return cooldownSeconds;
    }

    public String[] getDescription() {
        return description;
    }

    public boolean hasPower() {
        return powerName != null;
    }

    public GamePlayer getOwner() {
        return owner;
    }

    public void setOwner(GamePlayer owner) {
        this.owner = owner;
    }

    /** Fait partie des 7 Péchés (pas des alliés). */
    public boolean isSin() {
        return false;
    }

    /** Démon Écarlate ou Démon Gris (les « petits et grands titans » du mode). */
    public boolean isLesserDemon() {
        return false;
    }

    /** Reçoit la liste des Commandements à la révélation. */
    public boolean knowsCommandments() {
        return baseCamp == Camp.COMMANDEMENTS;
    }

    /** Ce que voient les pouvoirs d'enquête (Fraudrin se déguise). */
    public String getApparentName() {
        return name;
    }

    public Camp getApparentCamp() {
        return camp;
    }

    // ------------------------------------------------------------------ événements

    public void onAssign(Player self) {
    }

    /** @return true si le pouvoir a été utilisé (lance la recharge). */
    public boolean usePower(Player self) {
        return false;
    }

    /** Shift + clic droit sur l'objet de pouvoir. @return true si le rôle s'en sert (pas de recharge). */
    public boolean onSneakPower(Player self) {
        return false;
    }

    public void onSecond(Player self) {
    }

    public void onEpisode(Player self, int episode) {
    }

    public void onAttack(EntityDamageByEntityEvent e, Player self, Player victim, boolean melee) {
    }

    public void onDefend(EntityDamageByEntityEvent e, Player self, Player attacker, boolean melee) {
    }

    public void onDamage(EntityDamageEvent e, Player self) {
    }

    /** Appelé en dernier, avec les dégâts finaux : permet d'empêcher une mort. */
    public void onFinalDamage(EntityDamageEvent e, Player self) {
    }

    public void onKill(Player self, Player victim) {
    }

    /** Appelé pour chaque rôle vivant quand un joueur meurt. */
    public void onAnyDeath(GamePlayer victim, GamePlayer killer) {
    }

    public void onOwnDeath(Player self, GamePlayer killer) {
    }

    public void onShoot(EntityShootBowEvent e, Player self) {
    }

    public void onConsume(PlayerItemConsumeEvent e, Player self) {
    }

    // ------------------------------------------------------------------ outils

    protected GameManager game() {
        return GameManager.get();
    }

    protected SDSUHC plugin() {
        return SDSUHC.get();
    }

    protected static void msg(Player p, String text) {
        p.sendMessage("§6[SDS] §f" + text);
    }

    protected boolean chance(double probability) {
        return game().getRandom().nextDouble() < probability;
    }

    /** Pseudo du joueur vivant qui a ce rôle, ou null. */
    protected String nameOf(Class<? extends Role> type) {
        GamePlayer gp = game().findAlive(type);
        return gp == null ? null : gp.getName();
    }

    /** Envoie au joueur le pseudo d'un personnage qu'il connaît. */
    protected void tellKnown(Player self, String label, Class<? extends Role> type) {
        String n = nameOf(type);
        msg(self, label + " : " + (n == null ? "§7absent de la partie" : "§e" + n));
    }

    protected boolean isCommandment(Player p) {
        GamePlayer gp = game().get(p);
        return gp != null && gp.getRole() != null && gp.getRole().getCamp() == Camp.COMMANDEMENTS;
    }

    /** Joueurs autour, Commandements exclus (pour les pouvoirs des Commandements). */
    protected List<Player> enemiesAround(Player self, double radius) {
        List<Player> list = new ArrayList<Player>();
        for (Player t : Util.nearby(self, radius)) {
            if (!isCommandment(t)) {
                list.add(t);
            }
        }
        return list;
    }

    protected Player targetOrWarn(Player self, double range) {
        Player t = Util.target(self, range);
        if (t == null) {
            msg(self, "§cAucun joueur visé à moins de " + (int) range + " blocs.");
        }
        return t;
    }
}
