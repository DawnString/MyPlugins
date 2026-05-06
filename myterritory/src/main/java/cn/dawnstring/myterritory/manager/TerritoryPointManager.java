package cn.dawnstring.myterritory.manager;

import cn.dawnstring.myterritory.MyTerritory;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class TerritoryPointManager {

    private final MyTerritory plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;
    private final Map<UUID, Integer> pointsMap;

    public TerritoryPointManager(MyTerritory plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "points.yml");
        this.pointsMap = new HashMap<>();
        load();
    }

    public void load() {
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create points.yml!");
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        if (dataConfig.getConfigurationSection("points") != null) {
            for (String key : dataConfig.getConfigurationSection("points").getKeys(false)) {
                UUID uuid = UUID.fromString(key);
                int points = dataConfig.getInt("points." + key);
                pointsMap.put(uuid, points);
            }
        }
    }

    public void saveAll() {
        dataConfig.set("points", null);
        for (Map.Entry<UUID, Integer> entry : pointsMap.entrySet()) {
            dataConfig.set("points." + entry.getKey().toString(), entry.getValue());
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save points.yml!");
            e.printStackTrace();
        }
    }

    public int getPoints(UUID uuid) {
        return pointsMap.getOrDefault(uuid, 0);
    }

    public void setPoints(UUID uuid, int points) {
        pointsMap.put(uuid, Math.max(0, points));
        saveAll();
    }

    public void addPoints(UUID uuid, int amount) {
        int current = getPoints(uuid);
        setPoints(uuid, current + amount);
    }

    public boolean removePoints(UUID uuid, int amount) {
        int current = getPoints(uuid);
        if (current < amount) return false;
        setPoints(uuid, current - amount);
        return true;
    }

    public boolean hasEnoughPoints(UUID uuid, int amount) {
        return getPoints(uuid) >= amount;
    }
}
