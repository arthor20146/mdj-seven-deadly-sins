package fr.sds.uhc;

import fr.sds.uhc.roles.PechesRoles;
import fr.sds.uhc.roles.Role;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SDSCommand implements TabExecutor {

    private final SDSUHC plugin;
    private final GameManager game;

    public SDSCommand(SDSUHC plugin) {
        this.plugin = plugin;
        this.game = plugin.getGame();
    }

    private boolean allowed(CommandSender s, String perm) {
        if (s.hasPermission(perm) || s.hasPermission("sds.admin")) {
            return true;
        }
        s.sendMessage("§cTu n'as pas la permission (" + perm + ").");
        return false;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "help" : args[0].toLowerCase();
        String sub2 = args.length > 1 ? args[1].toLowerCase() : "";

        switch (sub) {
            case "start":
                if (allowed(sender, "sds.start")) {
                    game.start(sender);
                }
                return true;
            case "stop":
                if (allowed(sender, "sds.stop")) {
                    game.stop(true);
                }
                return true;
            case "reload":
                if (allowed(sender, "sds.reload")) {
                    plugin.reloadConfig();
                    plugin.getCompo().load();
                    sender.sendMessage("§aConfig et composition rechargées.");
                }
                return true;
            case "map":
                if (allowed(sender, "sds.map")) {
                    map(sender, sub2, args);
                }
                return true;
            case "compo":
                compo(sender, sub2);
                return true;
            case "scenarios":
            case "scenario":
            case "sc":
                if (sender instanceof Player) {
                    plugin.getScenarios().open((Player) sender);
                } else {
                    String sc = Scenarios.activeNames(plugin);
                    sender.sendMessage("§6Scénarios actifs : §f" + (sc.isEmpty() ? "aucun" : sc));
                }
                return true;
            case "config":
            case "reglages":
            case "settings":
                if (!(sender instanceof Player)) {
                    sender.sendMessage("§cLe menu des réglages s'ouvre en jeu.");
                } else if (allowed(sender, "sds.config")) {
                    plugin.getSettings().open((Player) sender);
                }
                return true;
            case "revive":
                if (allowed(sender, "sds.revive")) {
                    revive(sender, args);
                }
                return true;
            case "stuff":
                if (allowed(sender, "sds.stuff")) {
                    stuff(sender, args);
                }
                return true;
            default:
                break;
        }

        if (!(sender instanceof Player)) {
            help(sender);
            return true;
        }
        Player p = (Player) sender;
        GamePlayer gp = game.get(p);
        switch (sub) {
            case "role":
                if (!game.isPlaying() || gp == null) {
                    p.sendMessage("§cTu ne participes à aucune partie.");
                } else if (gp.getRole() == null) {
                    p.sendMessage("§7Les rôles n'ont pas encore été distribués.");
                } else {
                    game.sendRoleInfo(p, gp.getRole());
                }
                return true;
            case "pouvoir":
                game.tryPower(p);
                return true;
            case "alliance":
                game.allianceVote(p);
                return true;
            case "demon":
                if (gp != null && gp.isAlive() && gp.getRole() instanceof PechesRoles.Meliodas) {
                    ((PechesRoles.Meliodas) gp.getRole()).transform(p);
                } else {
                    p.sendMessage("§cSeul Meliodas peut libérer le démon.");
                }
                return true;
            default:
                help(sender);
                return true;
        }
    }

    private void map(CommandSender sender, String sub2, String[] args) {
        MapManager maps = plugin.getMaps();
        switch (sub2) {
            case "create":
                Long seed = null;
                if (args.length > 2) {
                    try {
                        seed = Long.parseLong(args[2]);
                    } catch (NumberFormatException e) {
                        seed = (long) args[2].hashCode();
                    }
                }
                maps.create(sender, seed);
                break;
            case "pregen":
                int radius = 0;
                if (args.length > 2) {
                    try {
                        radius = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        sender.sendMessage("§cRayon invalide : " + args[2]);
                        return;
                    }
                }
                maps.pregen(sender, radius);
                break;
            case "roof":
            case "foret":
                int r = 0;
                if (args.length > 2) {
                    try {
                        r = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        sender.sendMessage("§cRayon invalide : " + args[2]);
                        return;
                    }
                }
                maps.roofForest(sender, r, null);
                break;
            case "stop":
                maps.stopPregen(sender);
                break;
            case "tp":
                if (sender instanceof Player) {
                    maps.teleport((Player) sender);
                }
                break;
            default:
                maps.info(sender);
                sender.sendMessage("§e/sds map create [graine] §7- nouvelle map");
                sender.sendMessage("§e/sds map pregen [rayon] §7- pré-générer");
                sender.sendMessage("§e/sds map roof [rayon] §7- (re)faire la forêt noire du centre");
                sender.sendMessage("§e/sds map stop §7| §e/sds map tp §7| §e/sds map info");
                break;
        }
    }

    private void compo(CommandSender sender, String sub2) {
        if (sub2.equals("edit") || sub2.equals("reset")) {
            if (!allowed(sender, "sds.compo")) {
                return;
            }
            if (sub2.equals("reset")) {
                plugin.getCompo().reset();
                sender.sendMessage("§aComposition remise à celle du config.yml.");
            } else if (sender instanceof Player) {
                plugin.getCompo().open((Player) sender);
            }
            return;
        }
        if (game.isPlaying() && game.isRolesGiven()) {
            showRolesInGame(sender);
            return;
        }
        List<String> list = plugin.getCompo().getComposition();
        sender.sendMessage("§6§lComposition prévue §7(" + list.size() + " rôles)");
        sender.sendMessage(plugin.getCompo().summary());
        if (sender.hasPermission("sds.compo") || sender.hasPermission("sds.admin")) {
            sender.sendMessage("§e/sds compo edit §7pour la modifier.");
        }
    }

    private void revive(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage : /sds revive <joueur>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§c" + args[1] + " n'est pas connecté.");
            return;
        }
        game.revive(sender, target);
    }

    private void stuff(CommandSender sender, String[] args) {
        String who = args.length > 1 ? args[1] : (sender instanceof Player ? sender.getName() : "all");
        if (who.equalsIgnoreCase("all") || who.equals("*")) {
            int n = 0;
            for (Player p : Bukkit.getOnlinePlayers()) {
                GamePlayer gp = game.get(p);
                boolean inGame = gp != null && gp.isAlive();
                if (game.isPlaying() ? inGame : p.getGameMode() != GameMode.SPECTATOR) {
                    game.giveMaxStuff(p);
                    n++;
                }
            }
            sender.sendMessage("§aStuff max donné à " + n + " joueur(s).");
            return;
        }
        Player target = Bukkit.getPlayerExact(who);
        if (target == null) {
            sender.sendMessage("§c" + who + " n'est pas connecté.");
            return;
        }
        game.giveMaxStuff(target);
        if (target != sender) {
            sender.sendMessage("§aStuff max donné à " + target.getName() + ".");
        }
    }

    private void showRolesInGame(CommandSender sender) {
        Map<Camp, List<String>> byCamp = new LinkedHashMap<Camp, List<String>>();
        for (Camp c : Camp.values()) {
            byCamp.put(c, new ArrayList<String>());
        }
        for (GamePlayer gp : game.getPlayers()) {
            Role r = gp.getRole();
            if (r != null) {
                byCamp.get(r.getBaseCamp()).add(gp.isAlive() ? r.getName() : "§m" + r.getName() + "§f");
            }
        }
        sender.sendMessage("§6§lComposition de la partie");
        for (Map.Entry<Camp, List<String>> en : byCamp.entrySet()) {
            if (!en.getValue().isEmpty()) {
                sender.sendMessage(en.getKey().display() + " §7(" + en.getValue().size() + ") : §f" + GameManager.join(en.getValue()));
            }
        }
    }

    private void help(CommandSender s) {
        s.sendMessage("§6§lUHC Seven Deadly Sins");
        s.sendMessage("§e/sds role §7- voir son rôle");
        s.sendMessage("§e/sds pouvoir §7- utiliser son pouvoir");
        s.sendMessage("§e/sds demon §7- transformation de Meliodas");
        s.sendMessage("§e/sds compo §7- composition de la partie");
        s.sendMessage("§e/sds scenarios §7- scénarios de la partie");
        s.sendMessage("§e/sds alliance §7- accepter la victoire commune Péchés + Chevaliers");
        boolean admin = s.hasPermission("sds.admin");
        if (admin || s.hasPermission("sds.start") || s.hasPermission("sds.stop")) {
            s.sendMessage("§c/sds start §7| §c/sds stop §7- gérer la partie");
        }
        if (admin || s.hasPermission("sds.config")) {
            s.sendMessage("§c/sds config §7- menu des réglages (PvP, rôles, bordure, stuff, map)");
        }
        if (admin || s.hasPermission("sds.compo")) {
            s.sendMessage("§c/sds compo edit §7| §c/sds compo reset §7- choisir la composition");
        }
        if (admin || s.hasPermission("sds.map")) {
            s.sendMessage("§c/sds map §7- créer et pré-générer la map");
        }
        if (admin || s.hasPermission("sds.revive")) {
            s.sendMessage("§c/sds revive <joueur> §7- ressusciter un joueur mort");
        }
        if (admin || s.hasPermission("sds.stuff")) {
            s.sendMessage("§c/sds stuff [joueur|all] §7- donner le stuff max autorisé");
        }
        if (admin || s.hasPermission("sds.reload")) {
            s.sendMessage("§c/sds reload §7- recharger le config");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> options;
        if (args.length == 1) {
            options = new ArrayList<String>(Arrays.asList("role", "pouvoir", "demon", "alliance", "compo", "scenarios"));
            if (sender.hasPermission("sds.admin")) {
                options.addAll(Arrays.asList("start", "stop", "config", "map", "revive", "stuff", "reload"));
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("map")) {
            options = Arrays.asList("create", "pregen", "roof", "stop", "tp", "info");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("compo")) {
            options = Arrays.asList("edit", "reset");
        } else if (args.length == 2 && (args[0].equalsIgnoreCase("revive") || args[0].equalsIgnoreCase("stuff"))) {
            options = new ArrayList<String>();
            if (args[0].equalsIgnoreCase("stuff")) {
                options.add("all");
            }
            for (Player p : Bukkit.getOnlinePlayers()) {
                GamePlayer gp = game.get(p);
                if (args[0].equalsIgnoreCase("stuff") || (gp != null && !gp.isAlive())) {
                    options.add(p.getName());
                }
            }
        } else {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<String>();
        String cur = args[args.length - 1].toLowerCase();
        for (String o : options) {
            if (o.toLowerCase().startsWith(cur)) {
                out.add(o);
            }
        }
        return out;
    }
}
