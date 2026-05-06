package cn.dawnstring.myterritory.model;

import java.util.*;

public class TerritoryGroup {

    private final String name;
    private UUID ownerUuid;
    private final Set<TerritoryChunk> chunks;

    public TerritoryGroup(String name, UUID ownerUuid) {
        this.name = name;
        this.ownerUuid = ownerUuid;
        this.chunks = new HashSet<>();
    }

    public String getName() {
        return name;
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    public Set<TerritoryChunk> getChunks() {
        return Collections.unmodifiableSet(chunks);
    }

    public void addChunk(TerritoryChunk chunk) {
        chunks.add(chunk);
    }

    public void removeChunk(TerritoryChunk chunk) {
        chunks.remove(chunk);
    }

    public boolean containsChunk(TerritoryChunk chunk) {
        return chunks.contains(chunk);
    }

    public int getChunkCount() {
        return chunks.size();
    }
}
