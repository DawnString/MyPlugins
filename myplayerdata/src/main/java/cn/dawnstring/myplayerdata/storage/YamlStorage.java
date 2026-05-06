package cn.dawnstring.myplayerdata.storage;

import cn.dawnstring.myplayerdata.MyPlayerData;
import cn.dawnstring.myplayerdata.model.PlayerData;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class YamlStorage {

    private final MyPlayerData plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;

    public YamlStorage(MyPlayerData plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "players.yml");
        load();
    }

    public void load() {
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create players.yml!");
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void save() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save players.yml!");
            e.printStackTrace();
        }
    }

    public Map<UUID, PlayerData> loadAllPlayers() {
        Map<UUID, PlayerData> players = new HashMap<>();
        if (dataConfig.getConfigurationSection("players") == null) {
            return players;
        }
        for (String key : dataConfig.getConfigurationSection("players").getKeys(false)) {
            UUID uuid = UUID.fromString(key);
            String name = dataConfig.getString("players." + key + ".name");
            long registerTime = dataConfig.getLong("players." + key + ".registerTime");
            long firstLoginTime = dataConfig.getLong("players." + key + ".firstLoginTime");
            long lastLoginTime = dataConfig.getLong("players." + key + ".lastLoginTime");
            boolean online = false;

            PlayerData playerData = new PlayerData(uuid, name);
            playerData.setFirstLoginTime(firstLoginTime);
            playerData.setLastLoginTime(lastLoginTime);
            playerData.setOnline(online);

            players.put(uuid, playerData);
        }
        return players;
    }

    public void savePlayer(PlayerData playerData) {
        String key = playerData.getUuid().toString();
        dataConfig.set("players." + key + ".name", playerData.getName());
        dataConfig.set("players." + key + ".registerTime", playerData.getRegisterTime());
        dataConfig.set("players." + key + ".firstLoginTime", playerData.getFirstLoginTime());
        dataConfig.set("players." + key + ".lastLoginTime", playerData.getLastLoginTime());
        save();
    }

    public void saveAllPlayers(Map<UUID, PlayerData> players) {
        for (PlayerData playerData : players.values()) {
            String key = playerData.getUuid().toString();
            dataConfig.set("players." + key + ".name", playerData.getName());
            dataConfig.set("players." + key + ".registerTime", playerData.getRegisterTime());
            dataConfig.set("players." + key + ".firstLoginTime", playerData.getFirstLoginTime());
            dataConfig.set("players." + key + ".lastLoginTime", playerData.getLastLoginTime());
        }
        save();
    }
}
