package cn.dawnstring.myplayerdata.api;

import cn.dawnstring.myplayerdata.manager.PlayerDataManager;
import cn.dawnstring.myplayerdata.model.PlayerData;

import java.util.Collection;
import java.util.UUID;

public class PlayerDataAPI {

    private final PlayerDataManager playerDataManager;

    public PlayerDataAPI(PlayerDataManager playerDataManager) {
        this.playerDataManager = playerDataManager;
    }

    public PlayerData getPlayerData(UUID uuid) {
        return playerDataManager.getPlayerData(uuid);
    }

    public String getPlayerName(UUID uuid) {
        PlayerData data = playerDataManager.getPlayerData(uuid);
        return data != null ? data.getName() : null;
    }

    public UUID getPlayerUuid(String name) {
        for (PlayerData data : playerDataManager.getAllPlayers()) {
            if (data.getName().equalsIgnoreCase(name)) {
                return data.getUuid();
            }
        }
        return null;
    }

    public long getRegisterTime(UUID uuid) {
        PlayerData data = playerDataManager.getPlayerData(uuid);
        return data != null ? data.getRegisterTime() : 0;
    }

    public long getFirstLoginTime(UUID uuid) {
        PlayerData data = playerDataManager.getPlayerData(uuid);
        return data != null ? data.getFirstLoginTime() : 0;
    }

    public long getLastLoginTime(UUID uuid) {
        PlayerData data = playerDataManager.getPlayerData(uuid);
        return data != null ? data.getLastLoginTime() : 0;
    }

    public boolean isOnline(UUID uuid) {
        PlayerData data = playerDataManager.getPlayerData(uuid);
        return data != null && data.isOnline();
    }

    public boolean isRegistered(UUID uuid) {
        return playerDataManager.isRegistered(uuid);
    }

    public Collection<PlayerData> getAllPlayers() {
        return playerDataManager.getAllPlayers();
    }
}
