package fr.sds.uhc;

import org.bukkit.plugin.java.JavaPlugin;

public final class SDSUHC extends JavaPlugin {

    private static SDSUHC instance;
    private GameManager game;
    private MapManager maps;
    private CompoMenu compo;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        maps = new MapManager(this);
        maps.loadExisting();
        compo = new CompoMenu(this);
        game = new GameManager(this);
        getServer().getPluginManager().registerEvents(new GameListener(game), this);
        getServer().getPluginManager().registerEvents(compo, this);
        SDSCommand cmd = new SDSCommand(this);
        getCommand("sds").setExecutor(cmd);
        getCommand("sds").setTabCompleter(cmd);
        getLogger().info("UHC Seven Deadly Sins activé.");
    }

    @Override
    public void onDisable() {
        if (game != null) {
            game.stop(false);
        }
    }

    public static SDSUHC get() {
        return instance;
    }

    public GameManager getGame() {
        return game;
    }

    public MapManager getMaps() {
        return maps;
    }

    public CompoMenu getCompo() {
        return compo;
    }
}
