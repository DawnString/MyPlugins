package cn.dawnstring.myplayerdata;

import cn.dawnstring.myplayerdata.api.PlayerDataAPI;
import cn.dawnstring.myplayerdata.listener.PlayerListener;
import cn.dawnstring.myplayerdata.manager.PlayerDataManager;
import cn.dawnstring.myplayerdata.storage.YamlStorage;
import org.bukkit.plugin.java.JavaPlugin;

public final class MyPlayerData extends JavaPlugin {

    private static MyPlayerData instance;
    private PlayerDataManager playerDataManager;
    private YamlStorage yamlStorage;
    private PlayerDataAPI playerDataAPI;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        yamlStorage = new YamlStorage(this);
        playerDataManager = new PlayerDataManager(yamlStorage);
        playerDataAPI = new PlayerDataAPI(playerDataManager);

        getServer().getPluginManager().registerEvents(new PlayerListener(playerDataManager), this);

        getLogger().info("MyPlayerData has been enabled!");
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.saveAll();
        }
        getLogger().info("MyPlayerData has been disabled!");
    }

    public static MyPlayerData getInstance() {
        return instance;
    }

    public PlayerDataAPI getPlayerDataAPI() {
        return playerDataAPI;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }
}
