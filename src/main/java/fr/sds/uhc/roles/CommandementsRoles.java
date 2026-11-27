package fr.sds.uhc.roles;

import fr.sds.uhc.Camp;
import fr.sds.uhc.GamePlayer;
import fr.sds.uhc.Util;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Camp des Dix Commandements. Leurs pouvoirs de zone épargnent les autres Commandements. */
public final class CommandementsRoles {

    private CommandementsRoles() {
    }

    // ================================================================== ZELDRIS
    public static class Zeldris extends Role {
        public Zeldris() {
            super("zeldris", "Zeldris", Camp.COMMANDEMENTS, "Ominous Nebula", 480,
                    "Commandement de la Piété, chef des Dix Commandements.",
                    "Piété : les ennemis à 10 blocs qui vous tournent le dos ont Lenteur I + Faiblesse I.",
                    "Ominous Nebula : attire vers vous les ennemis à 8 blocs et leur inflige 1 cœur.");
        }

        @Override
        public void onSecond(Player self) {
            for (Player t : enemiesAround(self, 10)) {
                Vector toZeldris = self.getLocation().toVector().subtract(t.getLocation().toVector()).setY(0);
                Vector facing = t.getLocation().getDirection().setY(0);
                if (toZeldris.lengthSquared() < 0.01 || facing.lengthSquared() < 0.01) {
                    continue;
                }
                if (toZeldris.normalize().dot(facing.normalize()) < -0.5) {
                    Util.effect(t, PotionEffectType.SLOW, 0, 40);
                    Util.effect(t, PotionEffectType.WEAKNESS, 0, 40);
                }
            }
        }

        @Override
        public boolean usePower(Player self) {
            List<Player> targets = enemiesAround(self, 8);
            if (targets.isEmpty()) {
                msg(self, "§cAucun ennemi à attirer.");
                return false;
            }
            for (Player t : targets) {
                Util.powerDamage(t, 2, self);
                Vector v = self.getLocation().toVector().subtract(t.getLocation().toVector());
                if (v.lengthSquared() > 0.01) {
                    t.setVelocity(v.normalize().multiply(1.3).setY(0.35));
                }
            }
            Util.sound(self, Sound.ENDERMAN_TELEPORT);
            return true;
        }
    }

    // ================================================================== ESTAROSSA
    public static class Estarossa extends Role {
        private final Map<UUID, Long> lastHits = new HashMap<UUID, Long>();

        public Estarossa() {
            super("estarossa", "Estarossa", Camp.COMMANDEMENTS, "Ténèbres", 420,
                    "Commandement de l'Amour.",
                    "Amour : un joueur qui vous a frappé depuis moins de 30 s vous inflige 30 % de dégâts en moins.",
                    "Ténèbres : Cécité 5 s aux ennemis à 10 blocs.");
        }

        @Override
        public void onDefend(EntityDamageByEntityEvent e, Player self, Player attacker, boolean melee) {
            long now = System.currentTimeMillis();
            Long last = lastHits.get(attacker.getUniqueId());
            if (last != null && now - last < 30000L) {
                e.setDamage(e.getDamage() * 0.7);
            }
            lastHits.put(attacker.getUniqueId(), now);
        }

        @Override
        public boolean usePower(Player self) {
            List<Player> targets = enemiesAround(self, 10);
            if (targets.isEmpty()) {
                msg(self, "§cAucun ennemi autour de vous.");
                return false;
            }
            for (Player t : targets) {
                Util.effect(t, PotionEffectType.BLINDNESS, 0, 100);
            }
            Util.sound(self, Sound.WITHER_IDLE);
            return true;
        }
    }

    // ================================================================== GALAND
    public static class Galand extends Role {
        private final Map<UUID, Long> hits = new HashMap<UUID, Long>();

        public Galand() {
            super("galand", "Galand", Camp.COMMANDEMENTS, "Critical Over", 600,
                    "Commandement de la Vérité.",
                    "Vérité : celui qui vous frappe puis s'enfuit à plus de 15 blocs dans les 15 s est pétrifié 6 s et perd 3 cœurs.",
                    "Critical Over : Force II + Résistance I pendant 30 s.");
        }

        @Override
        public void onDefend(EntityDamageByEntityEvent e, Player self, Player attacker, boolean melee) {
            if (!isCommandment(attacker)) {
                hits.put(attacker.getUniqueId(), System.currentTimeMillis());
            }
        }

        @Override
        public void onSecond(Player self) {
            long now = System.currentTimeMillis();
            Iterator<Map.Entry<UUID, Long>> it = hits.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, Long> en = it.next();
                if (now - en.getValue() > 15000L) {
                    it.remove();
                    continue;
                }
                Player a = Bukkit.getPlayer(en.getKey());
                GamePlayer ga = a == null ? null : game().get(a);
                if (ga == null || !ga.isAlive()) {
                    it.remove();
                    continue;
                }
                if (!a.getWorld().equals(self.getWorld()) || a.getLocation().distance(self.getLocation()) > 15) {
                    it.remove();
                    petrify(a, self);
                }
            }
        }

        private void petrify(Player a, Player self) {
            a.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 120, 10), true);
            a.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, 120, 250), true);
            a.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 120, 0), true);
            Util.powerDamage(a, 6, self);
            msg(a, "§5Vous avez fui le combat... Commandement de la Vérité : vous êtes pétrifié !");
            msg(self, "§e" + a.getName() + " §fa fui : il est pétrifié.");
            Util.sound(a, Sound.ANVIL_LAND);
        }

        @Override
        public boolean usePower(Player self) {
            Util.effect(self, PotionEffectType.INCREASE_DAMAGE, 1, 600);
            Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 600);
            Util.sound(self, Sound.IRONGOLEM_THROW);
            return true;
        }
    }

    // ================================================================== MONSPEET
    public static class Monspeet extends Role {
        public Monspeet() {
            super("monspeet", "Monspeet", Camp.COMMANDEMENTS, "Silence", 600,
                    "Commandement de la Réticence.",
                    "Silence : bloque le pouvoir du joueur visé (20 blocs) pendant 5 minutes.",
                    "Passif : vos coups ont 20 % de chances d'enflammer (Hellblaze).");
        }

        @Override
        public boolean usePower(Player self) {
            Player t = targetOrWarn(self, 20);
            if (t == null) {
                return false;
            }
            game().get(t).setSilencedUntil(System.currentTimeMillis() + 300000L);
            msg(t, "§5Vous êtes réduit au silence : votre pouvoir est bloqué 5 minutes.");
            msg(self, "§e" + t.getName() + " §fest réduit au silence.");
            return true;
        }

        @Override
        public void onAttack(EntityDamageByEntityEvent e, Player self, Player victim, boolean melee) {
            if (melee && chance(0.2)) {
                victim.setFireTicks(80);
            }
        }
    }

    // ================================================================== DERIERI
    public static class Derieri extends Role {
        private long lastHit;
        private int combo;

        public Derieri() {
            super("derieri", "Derieri", Camp.COMMANDEMENTS, "Élan", 480,
                    "Commandement de la Pureté.",
                    "Combo Star : chaque coup enchaîné (moins de 2 s d'écart) fait +5 % de dégâts, jusqu'à +50 %. Remis à zéro si vous êtes touchée.",
                    "Élan : Vitesse II pendant 20 secondes.");
        }

        @Override
        public void onAttack(EntityDamageByEntityEvent e, Player self, Player victim, boolean melee) {
            if (!melee) {
                return;
            }
            long now = System.currentTimeMillis();
            combo = (now - lastHit <= 2000L) ? Math.min(10, combo + 1) : 0;
            lastHit = now;
            if (combo > 0) {
                e.setDamage(e.getDamage() * (1 + 0.05 * combo));
                if (combo == 10) {
                    self.playSound(self.getLocation(), Sound.NOTE_PLING, 1f, 2f);
                }
            }
        }

        @Override
        public void onDefend(EntityDamageByEntityEvent e, Player self, Player attacker, boolean melee) {
            combo = 0;
        }

        @Override
        public boolean usePower(Player self) {
            Util.effect(self, PotionEffectType.SPEED, 1, 400);
            return true;
        }
    }

    // ================================================================== DROLE
    public static class Drole extends Role {
        public Drole() {
            super("drole", "Drole", Camp.COMMANDEMENTS, "Ground Gladius", 480,
                    "Commandement de la Patience, le géant.",
                    "Ground Gladius : onde de choc, 3 cœurs et projection en l'air des ennemis à 6 blocs.",
                    "Passif : Résistance I quand vous avez 5 cœurs ou moins.");
        }

        @Override
        public void onSecond(Player self) {
            if (self.getHealth() <= 10) {
                Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 40);
            }
        }

        @Override
        public boolean usePower(Player self) {
            List<Player> targets = enemiesAround(self, 6);
            if (targets.isEmpty()) {
                msg(self, "§cAucun ennemi à portée.");
                return false;
            }
            for (Player t : targets) {
                Util.powerDamage(t, 6, self);
                t.setVelocity(new Vector(0, 1.2, 0));
            }
            Util.sound(self, Sound.EXPLODE);
            return true;
        }
    }

    // ================================================================== GLOXINIA
    public static class Gloxinia extends Role {
        public Gloxinia() {
            super("gloxinia", "Gloxinia", Camp.COMMANDEMENTS, "Arbre Sacré", 600,
                    "Commandement du Repos, ancien roi des Fées.",
                    "Arbre Sacré : Régénération II 10 s pour vous et les Commandements à 10 blocs.",
                    "Passif : vos coups ont 15 % de chances d'empoisonner 3 s.");
        }

        @Override
        public boolean usePower(Player self) {
            Util.effect(self, PotionEffectType.REGENERATION, 1, 200);
            for (Player t : Util.nearby(self, 10)) {
                if (isCommandment(t)) {
                    Util.effect(t, PotionEffectType.REGENERATION, 1, 200);
                    msg(t, "§aGloxinia vous régénère.");
                }
            }
            return true;
        }

        @Override
        public void onAttack(EntityDamageByEntityEvent e, Player self, Player victim, boolean melee) {
            if (melee && chance(0.15)) {
                Util.effect(victim, PotionEffectType.POISON, 0, 60);
            }
        }
    }

    // ================================================================== GRAYROAD
    public static class Grayroad extends Role {
        public Grayroad() {
            super("grayroad", "Grayroad", Camp.COMMANDEMENTS, "Nymphose", 600,
                    "Commandement du Pacifisme.",
                    "Pacifisme : quiconque tue un joueur à 20 blocs de vous perd 1 cœur maximum pour toujours.",
                    "Nymphose : Invisibilité 20 s + Vitesse I.");
        }

        @Override
        public void onAnyDeath(GamePlayer victim, GamePlayer killer) {
            if (killer == null || killer == owner || !owner.isAlive()) {
                return;
            }
            Player self = owner.getPlayer();
            Player k = killer.getPlayer();
            if (self == null || k == null || !k.getWorld().equals(self.getWorld())) {
                return;
            }
            if (k.getLocation().distance(self.getLocation()) <= 20) {
                k.setMaxHealth(Math.max(2, k.getMaxHealth() - 2));
                msg(k, "§5Vous avez tué en présence de Grayroad... Commandement du Pacifisme : -1 cœur maximum.");
            }
        }

        @Override
        public boolean usePower(Player self) {
            Util.effect(self, PotionEffectType.INVISIBILITY, 0, 400);
            Util.effect(self, PotionEffectType.SPEED, 0, 400);
            return true;
        }
    }

    // ================================================================== FRAUDRIN
    public static class Fraudrin extends Role {
        public Fraudrin() {
            super("fraudrin", "Fraudrin", Camp.COMMANDEMENTS, "Forme Géante", 600,
                    "Commandement de l'Abnégation.",
                    "Possession : face aux pouvoirs d'enquête, vous apparaissez comme Dreyfus, Chevalier Sacré.",
                    "Forme Géante : Force I + 4 cœurs d'absorption pendant 60 s.");
        }

        @Override
        public String getApparentName() {
            return "Dreyfus";
        }

        @Override
        public Camp getApparentCamp() {
            return Camp.CHEVALIERS;
        }

        @Override
        public boolean usePower(Player self) {
            Util.effect(self, PotionEffectType.INCREASE_DAMAGE, 0, 1200);
            self.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 1200, 1), true);
            Util.sound(self, Sound.ENDERDRAGON_GROWL);
            return true;
        }
    }

    // ================================================================== MELASCULA
    public static class Melascula extends Role {
        private int bonus;

        public Melascula() {
            super("melascula", "Melascula", Camp.COMMANDEMENTS, "Poison Mortel", 480,
                    "Commandement de la Foi.",
                    "Dévoreuse d'âmes : +1 cœur maximum par kill, jusqu'à +3.",
                    "Poison Mortel : Poison II pendant 8 s sur le joueur visé (15 blocs).");
        }

        @Override
        public void onKill(Player self, Player victim) {
            if (bonus < 3) {
                bonus++;
                self.setMaxHealth(self.getMaxHealth() + 2);
                Util.heal(self, 2);
                msg(self, "§5Vous dévorez une âme : +1 cœur maximum (" + bonus + "/3).");
            }
        }

        @Override
        public boolean usePower(Player self) {
            Player t = targetOrWarn(self, 15);
            if (t == null) {
                return false;
            }
            Util.effect(t, PotionEffectType.POISON, 1, 160);
            msg(t, "§2Un poison mortel coule dans vos veines !");
            return true;
        }
    }

    // ================================================================== DÉMONS (comme les petits et grands titans)
    /**
     * Démons de rang inférieur : ils connaissent les Commandements et sont connus d'eux.
     * Leur pouvoir est une forme démoniaque, qui se déclenche aussi toute seule après 50 coups d'épée.
     */
    public abstract static class LesserDemon extends Role {
        private static final int AUTO_HITS = 50;
        private final int formSeconds;
        private final double damageBonus;
        private final int extraHearts;
        private int swordHits;
        private long formUntil;
        private boolean inForm;

        protected LesserDemon(String id, String name, String power, int cooldown, int formSeconds, double damageBonus,
                              int extraHearts, String... description) {
            super(id, name, Camp.COMMANDEMENTS, power, cooldown, description);
            this.formSeconds = formSeconds;
            this.damageBonus = damageBonus;
            this.extraHearts = extraHearts;
        }

        @Override
        public boolean isLesserDemon() {
            return true;
        }

        public boolean isInForm() {
            return inForm;
        }

        @Override
        public void onAssign(Player self) {
            if (extraHearts > 0) {
                self.setMaxHealth(self.getMaxHealth() + extraHearts * 2);
                Util.heal(self, extraHearts * 2);
            }
            msg(self, "§7Coups d'épée avant la transformation automatique : §f0/" + AUTO_HITS);
        }

        @Override
        public boolean usePower(Player self) {
            if (inForm) {
                msg(self, "§cVous êtes déjà transformé.");
                return false;
            }
            transform(self, false);
            return true;
        }

        private void transform(Player self, boolean auto) {
            inForm = true;
            formUntil = System.currentTimeMillis() + formSeconds * 1000L;
            onTransform(self);
            msg(self, (auto ? "§450 coups d'épée : " : "") + "§4vous prenez votre forme démoniaque pendant " + formSeconds + " s ! §7(pas d'arc)");
            for (Player p : Util.nearby(self, 20)) {
                p.playSound(self.getLocation(), Sound.ENDERDRAGON_GROWL, 0.6f, 1.6f);
            }
            Util.sound(self, Sound.ENDERDRAGON_GROWL);
        }

        /** Effets donnés au début de la transformation. */
        protected abstract void onTransform(Player self);

        /** Effets entretenus chaque seconde pendant la transformation. */
        protected abstract void formTick(Player self);

        /** Effet en plus sur chaque coup en forme démoniaque. */
        protected void formHit(Player self, Player victim) {
        }

        @Override
        public void onSecond(Player self) {
            if (!inForm) {
                return;
            }
            if (System.currentTimeMillis() >= formUntil) {
                inForm = false;
                msg(self, "§7Vous reprenez votre forme normale.");
                return;
            }
            formTick(self);
        }

        @Override
        public void onAttack(EntityDamageByEntityEvent e, Player self, Player victim, boolean melee) {
            if (!melee) {
                return;
            }
            if (inForm) {
                e.setDamage(e.getDamage() * (1 + damageBonus));
                formHit(self, victim);
                return;
            }
            ItemStack hand = self.getItemInHand();
            if (hand != null && hand.getType().name().endsWith("_SWORD")) {
                swordHits++;
                if (swordHits % 10 == 0 && swordHits < AUTO_HITS) {
                    msg(self, "§7Coups d'épée : §f" + swordHits + "/" + AUTO_HITS);
                }
                if (swordHits >= AUTO_HITS) {
                    swordHits = 0;
                    transform(self, true);
                }
            }
        }

        @Override
        public void onShoot(EntityShootBowEvent e, Player self) {
            if (inForm) {
                e.setCancelled(true);
                msg(self, "§cImpossible de tirer à l'arc sous forme démoniaque.");
            }
        }
    }

    // ================================================================== DÉMON ÉCARLATE (petit titan, répétable)
    public static class DemonEcarlate extends LesserDemon {
        public DemonEcarlate() {
            super("demon_ecarlate", "Démon Écarlate", "Forme Écarlate", 480, 45, 0.15, 0,
                    "Petit démon au service des Commandements. Il peut y en avoir plusieurs.",
                    "Vous connaissez les Commandements, et ils vous connaissent.",
                    "Forme Écarlate (45 s) : Vitesse I, +15 % de dégâts de mêlée, vos coups enflamment 3 s. Pas d'arc pendant la forme.",
                    "Transformation automatique après 50 coups d'épée.");
        }

        @Override
        protected void onTransform(Player self) {
            Util.effect(self, PotionEffectType.SPEED, 0, 60);
        }

        @Override
        protected void formTick(Player self) {
            Util.effect(self, PotionEffectType.SPEED, 0, 60);
        }

        @Override
        protected void formHit(Player self, Player victim) {
            victim.setFireTicks(60);
        }
    }

    // ================================================================== DÉMON GRIS (grand titan)
    public static class DemonGris extends LesserDemon {
        public DemonGris() {
            super("demon_gris", "Démon Gris", "Forme Grise", 600, 60, 0.25, 2,
                    "Grand démon au service des Commandements, plus rare et plus puissant que les démons écarlates.",
                    "Passif : 12 cœurs maximum. Vous connaissez les Commandements, et ils vous connaissent.",
                    "Forme Grise (60 s) : Résistance I, 4 cœurs d'absorption, +25 % de dégâts de mêlée. Pas d'arc pendant la forme.",
                    "Transformation automatique après 50 coups d'épée.");
        }

        @Override
        protected void onTransform(Player self) {
            self.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 60 * 20, 1), true);
            Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 60);
        }

        @Override
        protected void formTick(Player self) {
            Util.effect(self, PotionEffectType.DAMAGE_RESISTANCE, 0, 60);
        }
    }
}
