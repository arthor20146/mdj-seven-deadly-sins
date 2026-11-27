package fr.sds.uhc.roles;

import fr.sds.uhc.Camp;
import fr.sds.uhc.GameManager;
import fr.sds.uhc.GamePlayer;
import fr.sds.uhc.Util;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

/** Rôles solitaires : ils gagnent seuls (sauf Chandler si Meliodas devient Meliodas Démon). */
public final class SolitairesRoles {

    private SolitairesRoles() {
    }

    // ================================================================== ARTHUR
    public static class Arthur extends Role {
        public Arthur() {
            super("arthur", "Arthur Pendragon", Camp.SOLO, "Chaos", 600,
                    "Roi de Camelot, porteur du Chaos.",
                    "Chaos : un effet au hasard (Force I 60 s, Résistance I 60 s, Régénération II 10 s, Vitesse II 60 s ou téléportation à 50 blocs).",
                    "Passif : 2 cœurs d'absorption à chaque épisode.");
        }

        @Override
        public void onEpisode(Player self, int episode) {
            self.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 24000, 0), true);
        }

        @Override
        public boolean usePower(Player self) {
            switch (game().getRandom().nextInt(5)) {
                case 0:
                    Util.effect(self, PotionEffectType.INCREASE_DAMAGE, 0, 1200);
                    msg(self, "§dChaos : Force I.");
                    break;
                case 1:
                    Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 1200);
                    msg(self, "§dChaos : Résistance I.");
                    break;
                case 2:
                    Util.effect(self, PotionEffectType.REGENERATION, 1, 200);
                    msg(self, "§dChaos : Régénération II.");
                    break;
                case 3:
                    Util.effect(self, PotionEffectType.SPEED, 1, 1200);
                    msg(self, "§dChaos : Vitesse II.");
                    break;
                default:
                    self.teleport(game().randomLocationAround(self.getLocation(), 50));
                    msg(self, "§dChaos : téléportation !");
                    break;
            }
            Util.sound(self, Sound.ENDERMAN_TELEPORT);
            return true;
        }
    }

    // ================================================================== HENDRICKSON
    public static class Hendrickson extends Role {
        public Hendrickson() {
            super("hendrickson", "Hendrickson", Camp.SOLO, "Acide", 360,
                    "Ancien Grand Maître, druide au sang de démon.",
                    "Sang de démon : 12 cœurs maximum au lieu de 10.",
                    "Acide : Poison I + Faiblesse I pendant 10 s aux joueurs à 6 blocs.");
        }

        @Override
        public void onAssign(Player self) {
            self.setMaxHealth(self.getMaxHealth() + 4);
            Util.heal(self, 4);
        }

        @Override
        public boolean usePower(Player self) {
            List<Player> targets = Util.nearby(self, 6);
            if (targets.isEmpty()) {
                msg(self, "§cPersonne à portée.");
                return false;
            }
            for (Player t : targets) {
                Util.effect(t, PotionEffectType.POISON, 0, 200);
                Util.effect(t, PotionEffectType.WEAKNESS, 0, 200);
                msg(t, "§2Un acide vous ronge !");
            }
            Util.sound(self, Sound.FIZZ);
            return true;
        }
    }

    // ================================================================== CHANDLER
    public static class Chandler extends Role {
        public Chandler() {
            super("chandler", "Chandler", Camp.SOLO, "Feu Noir", 420,
                    "Précepteur de Meliodas, l'un des Anciens.",
                    "Feu Noir : enflamme 8 s les joueurs à 6 blocs et leur inflige 1,5 cœur.",
                    "Vous connaissez Meliodas. S'il devient Meliodas Démon, vous gagnez avec lui.");
        }

        @Override
        public void onAssign(Player self) {
            tellKnown(self, "Le jeune maître Meliodas", PechesRoles.Meliodas.class);
        }

        @Override
        public boolean usePower(Player self) {
            List<Player> targets = Util.nearby(self, 6);
            GamePlayer master = game().findAlive(PechesRoles.Meliodas.class);
            if (targets.isEmpty()) {
                msg(self, "§cPersonne à portée.");
                return false;
            }
            for (Player t : targets) {
                if (getCamp() == Camp.MELIODAS_DEMON && master != null && t.equals(master.getPlayer())) {
                    continue;
                }
                t.setFireTicks(160);
                Util.powerDamage(t, 3, self);
            }
            Util.sound(self, Sound.GHAST_FIREBALL);
            return true;
        }
    }

    // ================================================================== CUSACK
    public static class Cusack extends Role {
        private boolean vengeance;

        public Cusack() {
            super("cusack", "Cusack", Camp.SOLO, "Berceuse", 480,
                    "Précepteur de Zeldris, l'un des Anciens.",
                    "Berceuse : le joueur visé (15 blocs) s'endort 5 s (Lenteur IV, Cécité, Faiblesse II).",
                    "Vous connaissez Zeldris. S'il meurt, vous gagnez Force I pour toujours.");
        }

        @Override
        public void onAssign(Player self) {
            tellKnown(self, "Zeldris", CommandementsRoles.Zeldris.class);
        }

        @Override
        public void onAnyDeath(GamePlayer victim, GamePlayer killer) {
            if (!vengeance && victim.getRole() instanceof CommandementsRoles.Zeldris) {
                vengeance = true;
                Player self = owner.getPlayer();
                if (self != null) {
                    msg(self, "§4Zeldris est tombé. Votre soif de vengeance vous donne Force I.");
                }
            }
        }

        @Override
        public void onSecond(Player self) {
            if (vengeance) {
                Util.effect(self, PotionEffectType.INCREASE_DAMAGE, 0, 60);
            }
        }

        @Override
        public boolean usePower(Player self) {
            Player t = targetOrWarn(self, 15);
            if (t == null) {
                return false;
            }
            Util.effect(t, PotionEffectType.SLOW, 3, 100);
            Util.effect(t, PotionEffectType.BLINDNESS, 0, 100);
            Util.effect(t, PotionEffectType.WEAKNESS, 1, 100);
            msg(t, "§dUne berceuse vous plonge dans le sommeil...");
            return true;
        }
    }

    // ================================================================== ROI DES DÉMONS
    public static class RoiDesDemons extends Role {
        private int absorbed;

        public RoiDesDemons() {
            super("roi_demons", "Roi des Démons", Camp.SOLO, "Châtiment Démoniaque", 600,
                    "Souverain du clan des démons, créateur des Dix Commandements.",
                    "Passif : 14 cœurs maximum et Résistance I la nuit.",
                    "Vous connaissez les Commandements (eux ne vous connaissent pas). Chaque Commandement mort vous rend +1 cœur maximum (jusqu'à +3).",
                    "Châtiment Démoniaque : Wither I + Faiblesse I pendant 10 s aux joueurs à 8 blocs.");
        }

        @Override
        public void onAssign(Player self) {
            self.setMaxHealth(self.getMaxHealth() + 8);
            Util.heal(self, 8);
            List<String> names = new ArrayList<String>();
            for (GamePlayer gp : game().getAlivePlayers()) {
                if (gp.getRole() != null && gp.getRole().knowsCommandments()) {
                    names.add(gp.getName());
                }
            }
            msg(self, "§4Vos Commandements : §f" + (names.isEmpty() ? "aucun" : GameManager.join(names)));
        }

        @Override
        public void onSecond(Player self) {
            if (!game().isDay()) {
                Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 60);
            }
        }

        @Override
        public void onAnyDeath(GamePlayer victim, GamePlayer killer) {
            Role r = victim.getRole();
            if (absorbed >= 3 || r == null || r.getBaseCamp() != Camp.COMMANDEMENTS || r.isLesserDemon()) {
                return;
            }
            Player self = owner.getPlayer();
            if (self == null) {
                return;
            }
            absorbed++;
            self.setMaxHealth(self.getMaxHealth() + 2);
            msg(self, "§4Le commandement de " + r.getName() + " vous revient : +1 cœur maximum (" + absorbed + "/3).");
        }

        @Override
        public boolean usePower(Player self) {
            List<Player> targets = Util.nearby(self, 8);
            if (targets.isEmpty()) {
                msg(self, "§cPersonne à portée.");
                return false;
            }
            for (Player t : targets) {
                Util.effect(t, PotionEffectType.WITHER, 0, 200);
                Util.effect(t, PotionEffectType.WEAKNESS, 0, 200);
                msg(t, "§4Une volonté démoniaque vous écrase...");
            }
            Util.sound(self, Sound.WITHER_SHOOT);
            return true;
        }
    }

    // ================================================================== DIVINITÉ SUPRÊME
    public static class DiviniteSupreme extends Role {
        public DiviniteSupreme() {
            super("divinite", "Divinité Suprême", Camp.SOLO, "Jugement Divin", 600,
                    "Reine du clan des déesses, mère d'Elizabeth.",
                    "Passif : 14 cœurs maximum et Résistance I le jour.",
                    "Vous connaissez Elizabeth.",
                    "Jugement Divin : un éclair frappe les joueurs à 8 blocs (2 cœurs chacun) et vous gagnez Régénération I pendant 10 s.");
        }

        @Override
        public void onAssign(Player self) {
            self.setMaxHealth(self.getMaxHealth() + 8);
            Util.heal(self, 8);
            tellKnown(self, "Votre fille Elizabeth", PechesRoles.Elizabeth.class);
        }

        @Override
        public void onSecond(Player self) {
            if (game().isDay()) {
                Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 60);
            }
        }

        @Override
        public boolean usePower(Player self) {
            List<Player> targets = Util.nearby(self, 8);
            if (targets.isEmpty()) {
                msg(self, "§cPersonne à juger ici.");
                return false;
            }
            for (Player t : targets) {
                t.getWorld().strikeLightningEffect(t.getLocation());
                Util.powerDamage(t, 4, self);
            }
            Util.effect(self, PotionEffectType.REGENERATION, 0, 200);
            return true;
        }
    }
}
