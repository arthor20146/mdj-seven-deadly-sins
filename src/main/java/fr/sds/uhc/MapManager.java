package fr.sds.uhc;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.TreeType;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.command.CommandSender;
import org.bukkit.Chunk;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldInitEvent;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Map de la partie : création d'un monde neuf (graine aléatoire, pas d'océan au centre)
 * et pré-génération des chunks depuis le jeu, sans plugin externe.
 */
public class MapManager implements Listener {

    private final SDSUHC plugin;
    private BukkitTask pregenTask;
    private BukkitTask roofTask;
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
        return pregenTask != null || roofTask != null;
    }

    // ------------------------------------------------------------------ création

    public void create(final CommandSender sender, Long fixedSeed) {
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
        if (roofEnabled()) {
            sender.sendMessage("§2Le centre (" + roofRadius() + " blocs) est généré directement en forêt noire.");
        }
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
            sender.sendMessage("§cUne génération est déjà en cours (" + pregenStatus + "). §e/sds map stop §cpour l'arrêter.");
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
        if (pregenTask == null && roofTask == null) {
            sender.sendMessage("§7Aucune génération en cours.");
            return;
        }
        if (roofTask != null) {
            roofTask.cancel();
            roofTask = null;
        }
        if (pregenTask != null) {
            pregenTask.cancel();
            pregenTask = null;
        }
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

    // ------------------------------------------------------------------ forêt noire générée avec les chunks

    /** Ajoute le générateur de forêt noire à la map SDS avant que son premier chunk soit créé. */
    @EventHandler
    public void onWorldInit(WorldInitEvent e) {
        if (e.getWorld().getName().equals(worldName()) && roofEnabled()) {
            e.getWorld().getPopulators().add(new RoofPopulator());
        }
    }

    /** Pendant la génération de chaque chunk du centre : biome Roofed Forest, herbe, chênes noirs et champignons géants. */
    private class RoofPopulator extends BlockPopulator {
        @Override
        public void populate(World w, Random random, Chunk chunk) {
            int r = roofRadius();
            int bx = chunk.getX() << 4, bz = chunk.getZ() << 4;
            if (Math.min(Math.abs(bx), Math.abs(bx + 15)) > r || Math.min(Math.abs(bz), Math.abs(bz + 15)) > r) {
                return;
            }
            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    int x = bx + dx, z = bz + dz;
                    if (x * x + z * z <= r * r) {
                        w.setBiome(x, z, Biome.ROOFED_FOREST);
                    }
                }
            }
            // arbres à l'intérieur du chunk (2 à 13) pour ne pas trop déborder sur les chunks voisins
            for (int gx = 2; gx <= 12; gx += 5) {
                for (int gz = 2; gz <= 12; gz += 5) {
                    int tx = bx + gx + random.nextInt(2), tz = bz + gz + random.nextInt(2);
                    if (tx * tx + tz * tz > (r - 2) * (r - 2) || random.nextInt(100) >= 88) {
                        continue;
                    }
                    plantAt(w, random, tx, tz);
                }
            }
        }
    }

    /** Plante un chêne noir (ou un champignon géant) en préparant le sol. @return true si un arbre a poussé. */
    private boolean plantAt(World w, Random random, int tx, int tz) {
        Block g = ground(w, tx, tz);
        if (g == null) {
            return false;
        }
        for (int ax = 0; ax <= 1; ax++) {
            for (int az = 0; az <= 1; az++) {
                Block b = w.getBlockAt(tx + ax, g.getY(), tz + az);
                if (TO_GRASS.contains(b.getType()) || b.getType() == Material.GRASS) {
                    b.setType(Material.GRASS);
                }
            }
        }
        if (g.getType() != Material.GRASS) {
            return false;
        }
        Location at = new Location(w, tx, g.getY() + 1, tz);
        int roll = random.nextInt(100);
        TreeType type = roll < 6 ? TreeType.RED_MUSHROOM : (roll < 12 ? TreeType.BROWN_MUSHROOM : TreeType.DARK_OAK);
        return w.generateTree(at, type) || w.generateTree(at, TreeType.DARK_OAK);
    }

    // ------------------------------------------------------------------ forêt noire sur une map déjà générée (/sds map roof)

    private static final Set<Material> ABOVE_GROUND = new HashSet<Material>(Arrays.asList(
            Material.AIR, Material.LEAVES, Material.LEAVES_2, Material.LOG, Material.LOG_2, Material.LONG_GRASS,
            Material.YELLOW_FLOWER, Material.RED_ROSE, Material.DOUBLE_PLANT, Material.SNOW, Material.VINE,
            Material.DEAD_BUSH, Material.CACTUS, Material.SUGAR_CANE_BLOCK, Material.HUGE_MUSHROOM_1, Material.HUGE_MUSHROOM_2));
    private static final Set<Material> TO_GRASS = new HashSet<Material>(Arrays.asList(
            Material.SAND, Material.GRAVEL, Material.SNOW_BLOCK, Material.CLAY, Material.HARD_CLAY,
            Material.STAINED_CLAY, Material.MYCEL, Material.STONE, Material.SANDSTONE, Material.DIRT));

    private boolean roofEnabled() {
        return plugin.getConfig().getBoolean("map.roofed-forest.enabled", true);
    }

    private int roofRadius() {
        return plugin.getConfig().getInt("map.roofed-forest.radius", 300);
    }

    private static File roofMarker(World w) {
        return new File(w.getWorldFolder(), "sds_foret_noire.done");
    }

    private static boolean roofDone(World w) {
        return roofMarker(w).exists();
    }

    /** Bloc de sol (herbe, terre...) sous les arbres et plantes, ou null si eau ou lave. */
    private static Block ground(World w, int x, int z) {
        Block b = w.getBlockAt(x, Math.min(255, w.getHighestBlockYAt(x, z)), z);
        while (b.getY() > 1 && ABOVE_GROUND.contains(b.getType())) {
            b = b.getRelative(BlockFace.DOWN);
        }
        Material m = b.getType();
        if (m == Material.WATER || m == Material.STATIONARY_WATER || m == Material.LAVA || m == Material.STATIONARY_LAVA || m == Material.ICE) {
            return null;
        }
        return b;
    }

    /**
     * Transforme le centre de la map en forêt noire : biome Roofed Forest, sol en herbe,
     * chênes noirs serrés et quelques champignons géants. Étalé sur plusieurs ticks.
     * @param radius 0 = valeur du config (map.roofed-forest.radius)
     */
    public void roofForest(final CommandSender sender, int radius, final Runnable then) {
        final World w = getWorld();
        if (w == null) {
            sender.sendMessage("§cAucune map SDS. §e/sds map create §cd'abord.");
            return;
        }
        if (roofTask != null) {
            sender.sendMessage("§cLa forêt noire est déjà en cours de génération.");
            return;
        }
        final int r = radius > 0 ? radius : roofRadius();
        final int step = 5;
        final List<int[]> cells = new ArrayList<int[]>();
        for (int ring = 0; ring * step <= r + step; ring++) {
            for (int cx = -ring; cx <= ring; cx++) {
                for (int cz = -ring; cz <= ring; cz++) {
                    if (Math.max(Math.abs(cx), Math.abs(cz)) == ring) {
                        cells.add(new int[]{cx * step, cz * step});
                    }
                }
            }
        }
        final int perTick = Math.max(4, plugin.getConfig().getInt("map.roofed-forest.cells-per-tick", 25));
        final Random random = new Random(w.getSeed());
        sender.sendMessage("§2Génération de la forêt noire au centre (rayon " + r + " blocs)...");

        roofTask = new BukkitRunnable() {
            private int i = 0;
            private int trees = 0;
            private int lastPercent = -1;

            @Override
            public void run() {
                for (int n = 0; n < perTick && i < cells.size(); n++, i++) {
                    int x0 = cells.get(i)[0], z0 = cells.get(i)[1];
                    for (int dx = 0; dx < step; dx++) {
                        for (int dz = 0; dz < step; dz++) {
                            int x = x0 + dx, z = z0 + dz;
                            if (x * x + z * z <= r * r) {
                                w.setBiome(x, z, Biome.ROOFED_FOREST);
                            }
                        }
                    }
                    int tx = x0 + random.nextInt(step - 1), tz = z0 + random.nextInt(step - 1);
                    if (tx * tx + tz * tz > (r - 2) * (r - 2) || random.nextInt(100) >= 88) {
                        continue;
                    }
                    if (plantAt(w, random, tx, tz)) {
                        trees++;
                    }
                }
                int percent = (int) ((long) i * 100 / Math.max(1, cells.size()));
                pregenStatus = "forêt noire " + percent + " %";
                if (percent / 20 != lastPercent / 20) {
                    lastPercent = percent;
                    tell(sender, "§2Forêt noire : §e" + percent + " %");
                }
                if (i >= cells.size()) {
                    cancel();
                    roofTask = null;
                    pregenStatus = "forêt noire faite";
                    try {
                        roofMarker(w).createNewFile();
                    } catch (java.io.IOException e) {
                        plugin.getLogger().warning("Impossible d'écrire le marqueur de forêt noire : " + e.getMessage());
                    }
                    w.save();
                    tell(sender, "§a✔ Forêt noire terminée : " + trees + " arbres sur " + r + " blocs autour de 0,0.");
                    if (then != null) {
                        then.run();
                    }
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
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
        if (w != null && roofEnabled()) {
            sender.sendMessage("§7Forêt noire au centre : §fgénérée avec les chunks (" + roofRadius() + " blocs)");
        }
        sender.sendMessage("§7Génération : §f" + pregenStatus);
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
