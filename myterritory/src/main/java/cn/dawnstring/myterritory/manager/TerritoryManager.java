package cn.dawnstring.myterritory.manager;

import cn.dawnstring.myterritory.MyTerritory;
import cn.dawnstring.myterritory.model.TerritoryChunk;
import cn.dawnstring.myterritory.model.TerritoryGroup;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class TerritoryManager {

    private final MyTerritory plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;

    private final Map<String, TerritoryChunk> allChunks;
    private final Map<UUID, Set<TerritoryChunk>> playerChunks;
    private final Map<UUID, Map<String, TerritoryGroup>> playerGroups;

    public TerritoryManager(MyTerritory plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "territories.yml");
        this.allChunks = new HashMap<>();
        this.playerChunks = new HashMap<>();
        this.playerGroups = new HashMap<>();
        load();
    }

    public void load() {
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create territories.yml!");
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        if (dataConfig.getConfigurationSection("chunks") != null) {
            for (String key : dataConfig.getConfigurationSection("chunks").getKeys(false)) {
                String[] parts = key.split(",");
                if (parts.length != 3) continue;
                String worldName = parts[0];
                int chunkX = Integer.parseInt(parts[1]);
                int chunkZ = Integer.parseInt(parts[2]);
                String ownerStr = dataConfig.getString("chunks." + key + ".owner");
                UUID ownerUuid = UUID.fromString(ownerStr);

                TerritoryChunk chunk = new TerritoryChunk(worldName, chunkX, chunkZ, ownerUuid);
                allChunks.put(key, chunk);
                playerChunks.computeIfAbsent(ownerUuid, k -> new HashSet<>()).add(chunk);
            }
        }

        if (dataConfig.getConfigurationSection("groups") != null) {
            for (String ownerStr : dataConfig.getConfigurationSection("groups").getKeys(false)) {
                UUID ownerUuid = UUID.fromString(ownerStr);
                Map<String, TerritoryGroup> groups = new HashMap<>();
                playerGroups.put(ownerUuid, groups);

                for (String groupName : dataConfig.getConfigurationSection("groups." + ownerStr).getKeys(false)) {
                    TerritoryGroup group = new TerritoryGroup(groupName, ownerUuid);
                    List<String> chunkKeys = dataConfig.getStringList("groups." + ownerStr + "." + groupName + ".chunks");
                    for (String chunkKey : chunkKeys) {
                        TerritoryChunk chunk = allChunks.get(chunkKey);
                        if (chunk != null) {
                            group.addChunk(chunk);
                        }
                    }
                    groups.put(groupName, group);
                }
            }
        }
    }

    public void saveAll() {
        dataConfig.set("chunks", null);
        dataConfig.set("groups", null);

        for (Map.Entry<String, TerritoryChunk> entry : allChunks.entrySet()) {
            TerritoryChunk chunk = entry.getValue();
            dataConfig.set("chunks." + entry.getKey() + ".owner", chunk.getOwnerUuid().toString());
        }

        for (Map.Entry<UUID, Map<String, TerritoryGroup>> playerEntry : playerGroups.entrySet()) {
            UUID ownerUuid = playerEntry.getKey();
            for (Map.Entry<String, TerritoryGroup> groupEntry : playerEntry.getValue().entrySet()) {
                TerritoryGroup group = groupEntry.getValue();
                List<String> chunkKeys = new ArrayList<>();
                for (TerritoryChunk chunk : group.getChunks()) {
                    chunkKeys.add(chunk.getCoordinateString());
                }
                dataConfig.set("groups." + ownerUuid.toString() + "." + groupEntry.getKey() + ".chunks", chunkKeys);
            }
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save territories.yml!");
            e.printStackTrace();
        }
    }

    public TerritoryChunk addChunk(String worldName, int chunkX, int chunkZ, UUID ownerUuid) {
        String key = TerritoryChunk.formatCoordinate(worldName, chunkX, chunkZ);
        if (allChunks.containsKey(key)) {
            return null;
        }
        TerritoryChunk chunk = new TerritoryChunk(worldName, chunkX, chunkZ, ownerUuid);
        allChunks.put(key, chunk);
        playerChunks.computeIfAbsent(ownerUuid, k -> new HashSet<>()).add(chunk);
        saveAll();
        return chunk;
    }

    public boolean removeChunk(String worldName, int chunkX, int chunkZ, UUID requesterUuid) {
        String key = TerritoryChunk.formatCoordinate(worldName, chunkX, chunkZ);
        TerritoryChunk chunk = allChunks.get(key);
        if (chunk == null) return false;
        if (!chunk.getOwnerUuid().equals(requesterUuid)) return false;

        allChunks.remove(key);
        Set<TerritoryChunk> chunks = playerChunks.get(requesterUuid);
        if (chunks != null) {
            chunks.remove(chunk);
        }

        Map<String, TerritoryGroup> groups = playerGroups.get(requesterUuid);
        if (groups != null) {
            for (TerritoryGroup group : groups.values()) {
                group.removeChunk(chunk);
            }
        }

        saveAll();
        return true;
    }

    public boolean transferChunk(String worldName, int chunkX, int chunkZ, UUID fromUuid, UUID toUuid) {
        String key = TerritoryChunk.formatCoordinate(worldName, chunkX, chunkZ);
        TerritoryChunk chunk = allChunks.get(key);
        if (chunk == null) return false;
        if (!chunk.getOwnerUuid().equals(fromUuid)) return false;

        chunk.setOwnerUuid(toUuid);

        Set<TerritoryChunk> fromChunks = playerChunks.get(fromUuid);
        if (fromChunks != null) {
            fromChunks.remove(chunk);
        }
        playerChunks.computeIfAbsent(toUuid, k -> new HashSet<>()).add(chunk);

        Map<String, TerritoryGroup> fromGroups = playerGroups.get(fromUuid);
        if (fromGroups != null) {
            for (TerritoryGroup group : fromGroups.values()) {
                group.removeChunk(chunk);
            }
        }

        saveAll();
        return true;
    }

    public Set<TerritoryChunk> getPlayerChunks(UUID uuid) {
        return playerChunks.getOrDefault(uuid, Collections.emptySet());
    }

    public TerritoryChunk getChunk(String worldName, int chunkX, int chunkZ) {
        return allChunks.get(TerritoryChunk.formatCoordinate(worldName, chunkX, chunkZ));
    }

    public TerritoryGroup addGroup(UUID ownerUuid, String groupName) {
        Map<String, TerritoryGroup> groups = playerGroups.computeIfAbsent(ownerUuid, k -> new HashMap<>());
        if (groups.containsKey(groupName)) {
            return null;
        }
        TerritoryGroup group = new TerritoryGroup(groupName, ownerUuid);
        groups.put(groupName, group);
        saveAll();
        return group;
    }

    public boolean removeGroup(UUID ownerUuid, String groupName) {
        Map<String, TerritoryGroup> groups = playerGroups.get(ownerUuid);
        if (groups == null) return false;
        if (groups.remove(groupName) != null) {
            saveAll();
            return true;
        }
        return false;
    }

    public boolean addChunkToGroup(UUID ownerUuid, String groupName, String worldName, int chunkX, int chunkZ) {
        Map<String, TerritoryGroup> groups = playerGroups.get(ownerUuid);
        if (groups == null) return false;
        TerritoryGroup group = groups.get(groupName);
        if (group == null) return false;

        TerritoryChunk chunk = getChunk(worldName, chunkX, chunkZ);
        if (chunk == null) return false;
        if (!chunk.getOwnerUuid().equals(ownerUuid)) return false;

        group.addChunk(chunk);
        saveAll();
        return true;
    }

    public boolean removeChunkFromGroup(UUID ownerUuid, String groupName, String worldName, int chunkX, int chunkZ) {
        Map<String, TerritoryGroup> groups = playerGroups.get(ownerUuid);
        if (groups == null) return false;
        TerritoryGroup group = groups.get(groupName);
        if (group == null) return false;

        TerritoryChunk chunk = getChunk(worldName, chunkX, chunkZ);
        if (chunk == null) return false;

        group.removeChunk(chunk);
        saveAll();
        return true;
    }

    public boolean transferGroup(UUID fromUuid, UUID toUuid, String groupName) {
        Map<String, TerritoryGroup> fromGroups = playerGroups.get(fromUuid);
        if (fromGroups == null) return false;
        TerritoryGroup group = fromGroups.get(groupName);
        if (group == null) return false;

        fromGroups.remove(groupName);
        group.setOwnerUuid(toUuid);

        for (TerritoryChunk chunk : group.getChunks()) {
            chunk.setOwnerUuid(toUuid);
            Set<TerritoryChunk> fromChunks = playerChunks.get(fromUuid);
            if (fromChunks != null) {
                fromChunks.remove(chunk);
            }
            playerChunks.computeIfAbsent(toUuid, k -> new HashSet<>()).add(chunk);
        }

        Map<String, TerritoryGroup> toGroups = playerGroups.computeIfAbsent(toUuid, k -> new HashMap<>());
        toGroups.put(groupName, group);

        saveAll();
        return true;
    }

    public Map<String, TerritoryGroup> getPlayerGroups(UUID uuid) {
        return playerGroups.getOrDefault(uuid, Collections.emptyMap());
    }

    public TerritoryGroup getGroup(UUID ownerUuid, String groupName) {
        Map<String, TerritoryGroup> groups = playerGroups.get(ownerUuid);
        return groups != null ? groups.get(groupName) : null;
    }

    public TerritoryGroup getGroupByChunk(String worldName, int chunkX, int chunkZ) {
        TerritoryChunk chunk = getChunk(worldName, chunkX, chunkZ);
        if (chunk == null) return null;

        UUID ownerUuid = chunk.getOwnerUuid();
        Map<String, TerritoryGroup> groups = playerGroups.get(ownerUuid);
        if (groups == null) return null;

        for (TerritoryGroup group : groups.values()) {
            if (group.containsChunk(chunk)) {
                return group;
            }
        }
        return null;
    }
}