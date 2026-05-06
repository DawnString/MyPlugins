package cn.dawnstring.myop;

import cn.dawnstring.myplayerdata.MyPlayerData;
import cn.dawnstring.myplayerdata.api.PlayerDataAPI;
import cn.dawnstring.myop.command.OpCommand;
import cn.dawnstring.myop.manager.PermissionManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class MyOp extends JavaPlugin {

    private static MyOp instance;
    private PermissionManager permissionManager;
    private PlayerDataAPI playerDataAPI;

    @Override
    public void onEnable() {
        instance = this;

        MyPlayerData myPlayerData = (MyPlayerData) getServer().getPluginManager().getPlugin("MyPlayerData");
        if (myPlayerData == null) {
            getLogger().severe("MyPlayerData not found! Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        playerDataAPI = myPlayerData.getPlayerDataAPI();

        permissionManager = new PermissionManager(this);

        OpCommand opCommand = new OpCommand(this, permissionManager);
        getCommand("myop").setExecutor(opCommand);
        getCommand("myop").setTabCompleter(opCommand);

        getLogger().info("MyOp has been enabled!");
    }

    @Override
    public void onDisable() {
        if (permissionManager != null) {
            permissionManager.saveAll();
        }
        getLogger().info("MyOp has been disabled!");
    }

    public static MyOp getInstance() {
        return instance;
    }

    public PermissionManager getPermissionManager() {
        return permissionManager;
    }

    public PlayerDataAPI getPlayerDataAPI() {
        return playerDataAPI;
    }
}
