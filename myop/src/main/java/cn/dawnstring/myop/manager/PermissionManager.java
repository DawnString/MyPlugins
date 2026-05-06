package cn.dawnstring.myop.manager;

import cn.dawnstring.myop.MyOp;
import cn.dawnstring.myop.permission.PermissionLevel;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class PermissionManager {

    private final MyOp plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;
    private final Map<UUID, PermissionLevel> permissionMap;

    public PermissionManager(MyOp plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "permissions.yml");
        this.permissionMap = new HashMap<>();
        load();
    }

    public void load() {
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create permissions.yml!");
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        if (dataConfig.getConfigurationSection("permissions") != null) {
            for (String key : dataConfig.getConfigurationSection("permissions").getKeys(false)) {
                UUID uuid = UUID.fromString(key);
                String levelName = dataConfig.getString("permissions." + key);
                PermissionLevel level = PermissionLevel.fromName(levelName);
                if (level != null) {
                    permissionMap.put(uuid, level);
                }
            }
        }
    }

    public void saveAll() {
        dataConfig.set("permissions", null);
        for (Map.Entry<UUID, PermissionLevel> entry : permissionMap.entrySet()) {
            dataConfig.set("permissions." + entry.getKey().toString(), entry.getValue().name());
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save permissions.yml!");
            e.printStackTrace();
        }
    }

    public void setPermission(UUID uuid, PermissionLevel level) {
        permissionMap.put(uuid, level);
        saveAll();
    }

    public PermissionLevel getPermission(UUID uuid) {
        return permissionMap.getOrDefault(uuid, PermissionLevel.GUEST);
    }

    public boolean hasPermission(UUID uuid, PermissionLevel required) {
        return getPermission(uuid).isAtLeast(required);
    }

    public void removePermission(UUID uuid) {
        permissionMap.remove(uuid);
        saveAll();
    }

    public Map<UUID, PermissionLevel> getAllPermissions() {
        return Collections.unmodifiableMap(permissionMap);
    }
}
