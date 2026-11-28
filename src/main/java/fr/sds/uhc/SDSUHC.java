package fr.sds.uhc;

import org.bukkit.plugin.java.JavaPlugin;

public final class SDSUHC extends JavaPlugin {

    private static SDSUHC instance;
    private GameManager game;
    private MapManager maps;
    private CompoMenu compo;
    private SettingsMenu settings;
    private Scenarios scenarios;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        maps = new MapManager(this);
        // avant loadExisting() : la forêt noire du centre doit être branchée au monde dès son chargement
        getServer().getPluginManager().registerEvents(maps, this);
        maps.loadExisting();
        compo = new CompoMenu(this);
        game = new GameManager(this);
        getServer().getPluginManager().registerEvents(new GameListener(game), this);
        getServer().getPluginManager().registerEvents(compo, this);
        settings = new SettingsMenu(this);
        getServer().getPluginManager().registerEvents(settings, this);
        scenarios = new Scenarios(this);
        getServer().getPluginManager().registerEvents(scenarios, this);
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

    /** Recharge config.yml puis applique par-dessus les réglages faits en jeu (reglages.yml). */
    @Override
    public void reloadConfig() {
        super.reloadConfig();
        SettingsMenu.applyOverrides(this, super.getConfig());
    }

    public Scenarios getScenarios() {
        return scenarios;
    }

    public SettingsMenu getSettings() {
        return settings;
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
