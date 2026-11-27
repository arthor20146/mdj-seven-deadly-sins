package fr.sds.uhc;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.util.Random;

/**
 * Map de la partie : création d'un monde neuf (graine aléatoire, pas d'océan au centre)
 * et pré-génération des chunks depuis le jeu, sans plugin externe.
 */
public class MapManager {

    private final SDSUHC plugin;
    private BukkitTask pregenTask;
    private String pregenStatus = "aucune";

    public MapManager(SDSUHC plugin) {
        this.plugin = plugin;
    }

    public String worldName() {
        return plugin.getConfig().getString("map.world-name", "sds_uhc");
    }

    /** Recharge la map au démarrage du serveur si elle existe déjà sur le disque. */
    public void loadExisting() {
        File dir = new File(Bukkit.getWorldContainer(), worldName());
        if (dir.isDirectory() && Bukkit.getWorld(worldName()) == null) {
            plugin.getLogger().info("Chargement de la map " + worldName() + "...");
            Bukkit.createWorld(new WorldCreator(worldName()));
        }
    }

    public World getWorld() {
        return Bukkit.getWorld(worldName());
    }

    public boolean isPregenRunning() {
        return pregenTask != null;
    }

    // ------------------------------------------------------------------ création

    public void create(CommandSender sender, Long fixedSeed) {
        if (GameManager.get().isPlaying()) {
            sender.sendMessage("§cImpossible pendant une partie.");
            return;
        }
        if (isPregenRunning()) {
            stopPregen(sender);
        }
        World main = Bukkit.getWorlds().get(0);
        if (main.getName().equals(worldName())) {
            sender.sendMessage("§cLa map de la partie ne peut pas être le monde principal. Change map.world-name dans le config.");
            return;
        }
        deleteCurrent(main);

        Random random = new Random();
        boolean avoidOcean = plugin.getConfig().getBoolean("map.avoid-ocean-center", true);
        int tries = fixedSeed == null && avoidOcean ? 3 : 1;
        World w = null;
        long seed = 0;
        for (int i = 1; i <= tries; i++) {
            seed = fixedSeed != null ? fixedSeed : random.nextLong();
            sender.sendMessage("§7Création de la map (essai " + i + "/" + tries + ", graine §f" + seed + "§7)...");
            WorldCreator wc = new WorldCreator(worldName());
            wc.seed(seed);
            wc.environment(World.Environment.NORMAL);
            wc.type(WorldType.NORMAL);
            w = wc.createWorld();
            String biome = w.getBiome(0, 0).name();
            if (!biome.contains("OCEAN") || i == tries) {
                break;
            }
            sender.sendMessage("§7Océan au centre (" + biome + "), nouvelle graine...");
            deleteCurrent(main);
        }

        int y = w.getHighestBlockYAt(0, 0) + 1;
        w.setSpawnLocation(0, y, 0);
        w.getWorldBorder().setCenter(0, 0);
        w.getWorldBorder().setSize(plugin.getConfig().getInt("border.start-size", 2000));
        w.setGameRuleValue("naturalRegeneration", "false");
        sender.sendMessage("§a✔ Map §f" + worldName() + " §acréée. Graine : §f" + seed + "§a, biome au centre : §f" + w.getBiome(0, 0).name());
        sender.sendMessage("§7Lance maintenant §e/sds map pregen §7pour pré-générer la zone de jeu.");
    }

    private void deleteCurrent(World main) {
        World old = getWorld();
        if (old != null) {
            for (Player p : old.getPlayers()) {
                p.teleport(main.getSpawnLocation());
            }
            Bukkit.unloadWorld(old, false);
        }
        deleteFolder(new File(Bukkit.getWorldContainer(), worldName()));
    }

    private static void deleteFolder(File f) {
        if (!f.exists()) {
            return;
        }
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) {
                deleteFolder(c);
            }
        }
        if (!f.delete()) {
            f.deleteOnExit();
        }
    }

    // ------------------------------------------------------------------ pré-génération

    /** @param radius rayon en blocs autour de 0,0 ; 0 = la moitié de la bordure de départ + 32 blocs. */
    public void pregen(final CommandSender sender, int radius) {
        if (isPregenRunning()) {
            sender.sendMessage("§cUne pré-génération est déjà en cours (" + pregenStatus + "). §e/sds map stop §cpour l'arrêter.");
            return;
        }
        final World w = getWorld() != null ? getWorld() : Bukkit.getWorlds().get(0);
        if (getWorld() == null) {
            sender.sendMessage("§7Pas de map SDS créée : je pré-génère le monde principal §f" + w.getName() + "§7.");
        }
        if (radius <= 0) {
            radius = plugin.getConfig().getInt("border.start-size", 2000) / 2 + 32;
        }
        final int chunkRadius = (radius >> 4) + 1;
        final int perTick = Math.max(1, plugin.getConfig().getInt("map.pregen-chunks-per-tick", 4));
        final long total = (long) (2 * chunkRadius + 1) * (2 * chunkRadius + 1);
        sender.sendMessage("§7Pré-génération de §f" + total + " §7chunks (rayon " + radius + " blocs), " + perTick + " par tick. Le serveur peut ralentir un peu.");

        pregenTask = new BukkitRunnable() {
            private int ring = 0;
            private int index = 0;
            private long done = 0;
            private int lastPercent = -1;
            private final long started = System.currentTimeMillis();

            /** Position du index-ième chunk de l'anneau ring (carré autour de 0,0). */
            private int[] pos(int r, int i) {
                if (r == 0) {
                    return new int[]{0, 0};
                }
                int side = 2 * r;
                if (i < side) {
                    return new int[]{-r + i, -r};
                }
                if (i < 2 * side) {
                    return new int[]{r, -r + (i - side)};
                }
                if (i < 3 * side) {
                    return new int[]{r - (i - 2 * side), r};
                }
                return new int[]{-r, r - (i - 3 * side)};
            }

            @Override
            public void run() {
                for (int n = 0; n < perTick; n++) {
                    if (ring > chunkRadius) {
                        finish();
                        return;
                    }
                    int[] p = pos(ring, index);
                    w.loadChunk(p[0], p[1], true);
                    w.unloadChunkRequest(p[0], p[1]);
                    done++;
                    index++;
                    if (index >= Math.max(1, 8 * ring)) {
                        ring++;
                        index = 0;
                    }
                }
                int percent = (int) (done * 100 / total);
                pregenStatus = percent + " %";
                if (percent / 10 != lastPercent / 10) {
                    lastPercent = percent;
                    String msg = "§7Pré-génération : §e" + percent + " % §7(" + done + "/" + total + " chunks)";
                    tell(sender, msg);
                }
            }

            private void finish() {
                cancel();
                pregenTask = null;
                pregenStatus = "terminée";
                w.save();
                long s = (System.currentTimeMillis() - started) / 1000L;
                tell(sender, "§a✔ Pré-génération terminée en " + Util.format((int) s) + " (" + done + " chunks). La map est prête.");
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    public void stopPregen(CommandSender sender) {
        if (pregenTask == null) {
            sender.sendMessage("§7Aucune pré-génération en cours.");
            return;
        }
        pregenTask.cancel();
        pregenTask = null;
        pregenStatus = "arrêtée à " + pregenStatus;
        sender.sendMessage("§cPré-génération arrêtée (" + pregenStatus + ").");
    }

    private void tell(CommandSender sender, String msg) {
        if (sender instanceof Player && !((Player) sender).isOnline()) {
            plugin.getLogger().info(msg.replaceAll("§.", ""));
            return;
        }
        sender.sendMessage(msg);
        if (sender instanceof Player) {
            plugin.getLogger().info(msg.replaceAll("§.", ""));
        }
    }

    // ------------------------------------------------------------------ infos, téléportation

    public void info(CommandSender sender) {
        World w = getWorld();
        sender.sendMessage("§6§lMap de la partie");
        if (w == null) {
            sender.sendMessage("§7Aucune map SDS : la partie se jouera dans le monde §f" + Bukkit.getWorlds().get(0).getName() + "§7. §e/sds map create §7pour en créer une.");
        } else {
            sender.sendMessage("§7Monde : §f" + w.getName() + " §7| graine : §f" + w.getSeed());
            sender.sendMessage("§7Biome au centre : §f" + w.getBiome(0, 0).name() + " §7| bordure : §f" + (int) w.getWorldBorder().getSize());
        }
        sender.sendMessage("§7Pré-génération : §f" + pregenStatus);
    }

    public void teleport(Player p) {
        World w = getWorld();
        if (w == null) {
            p.sendMessage("§cAucune map SDS. §e/sds map create §cpour en créer une.");
            return;
        }
        Location l = w.getSpawnLocation();
        p.teleport(l);
        p.sendMessage("§7Téléporté sur la map §f" + w.getName() + "§7.");
    }
}
