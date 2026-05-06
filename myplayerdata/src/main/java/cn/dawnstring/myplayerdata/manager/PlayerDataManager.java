package cn.dawnstring.myplayerdata.manager;

import cn.dawnstring.myplayerdata.model.PlayerData;
import cn.dawnstring.myplayerdata.storage.YamlStorage;

import java.util.*;

public class PlayerDataManager {

    private final YamlStorage yamlStorage;
    private final Map<UUID, PlayerData> playerDataMap;

    public PlayerDataManager(YamlStorage yamlStorage) {
        this.yamlStorage = yamlStorage;
        this.playerDataMap = yamlStorage.loadAllPlayers();
    }

    public PlayerData getPlayerData(UUID uuid) {
        return playerDataMap.get(uuid);
    }

    public PlayerData getOrCreatePlayerData(UUID uuid, String name) {
        PlayerData data = playerDataMap.get(uuid);
        if (data == null) {
            data = new PlayerData(uuid, name);
            playerDataMap.put(uuid, data);
            yamlStorage.savePlayer(data);
        } else {
            if (!data.getName().equals(name)) {
                data.setName(name);
                yamlStorage.savePlayer(data);
            }
        }
        return data;
    }

    public void updatePlayerData(PlayerData playerData) {
        playerDataMap.put(playerData.getUuid(), playerData);
        yamlStorage.savePlayer(playerData);
    }

    public Collection<PlayerData> getAllPlayers() {
        return Collections.unmodifiableCollection(playerDataMap.values());
    }

    public void saveAll() {
        yamlStorage.saveAllPlayers(playerDataMap);
    }

    public boolean isRegistered(UUID uuid) {
        return playerDataMap.containsKey(uuid);
    }
}
