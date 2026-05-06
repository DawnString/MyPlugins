package cn.dawnstring.myterritory.model;

import java.util.UUID;

public class TerritoryChunk {

    private final String worldName;
    private final int chunkX;
    private final int chunkZ;
    private UUID ownerUuid;

    public TerritoryChunk(String worldName, int chunkX, int chunkZ, UUID ownerUuid) {
        this.worldName = worldName;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.ownerUuid = ownerUuid;
    }

    public String getWorldName() {
        return worldName;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    public String getCoordinateString() {
        return worldName + "," + chunkX + "," + chunkZ;
    }

    public static String formatCoordinate(String worldName, int chunkX, int chunkZ) {
        return worldName + "," + chunkX + "," + chunkZ;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof TerritoryChunk other)) return false;
        return worldName.equals(other.worldName) && chunkX == other.chunkX && chunkZ == other.chunkZ;
    }

    @Override
    public int hashCode() {
        return worldName.hashCode() * 31 + chunkX * 31 + chunkZ;
    }
}
