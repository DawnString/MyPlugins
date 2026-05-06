package cn.dawnstring.myterritory;

import cn.dawnstring.myplayerdata.MyPlayerData;
import cn.dawnstring.myplayerdata.api.PlayerDataAPI;
import cn.dawnstring.myterritory.command.MyTerritoryCommand;
import cn.dawnstring.myterritory.gui.TerritoryMenu;
import cn.dawnstring.myterritory.listener.TerritoryListener;
import cn.dawnstring.myterritory.manager.TerritoryManager;
import cn.dawnstring.myterritory.manager.TerritoryPointManager;
import cn.dawnstring.myterritory.manager.TeamManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class MyTerritory extends JavaPlugin {

    private static MyTerritory instance;
    private TerritoryManager territoryManager;
    private TerritoryPointManager territoryPointManager;
    private TeamManager teamManager;
    private TerritoryMenu territoryMenu;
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

        territoryManager = new TerritoryManager(this);
        territoryPointManager = new TerritoryPointManager(this);
        teamManager = new TeamManager(this);
        territoryMenu = new TerritoryMenu(this, territoryManager);

        MyTerritoryCommand commandExecutor = new MyTerritoryCommand(this, territoryManager, territoryPointManager, teamManager, territoryMenu);
        getCommand("myterritory").setExecutor(commandExecutor);
        getCommand("myterritory").setTabCompleter(commandExecutor);

        getServer().getPluginManager().registerEvents(new TerritoryListener(territoryManager, teamManager), this);
        getServer().getPluginManager().registerEvents(territoryMenu, this);

        getLogger().info("MyTerritory has been enabled!");
    }

    @Override
    public void onDisable() {
        if (territoryManager != null) {
            territoryManager.saveAll();
        }
        if (territoryPointManager != null) {
            territoryPointManager.saveAll();
        }
        if (teamManager != null) {
            teamManager.saveAll();
        }
        getLogger().info("MyTerritory has been disabled!");
    }

    public static MyTerritory getInstance() {
        return instance;
    }

    public TerritoryManager getTerritoryManager() {
        return territoryManager;
    }

    public TerritoryPointManager getTerritoryPointManager() {
        return territoryPointManager;
    }

    public TeamManager getTeamManager() {
        return teamManager;
    }

    public TerritoryMenu getTerritoryMenu() {
        return territoryMenu;
    }

    public PlayerDataAPI getPlayerDataAPI() {
        return playerDataAPI;
    }
}