package cn.dawnstring.myplayerdata.model;

import java.util.UUID;

public class PlayerData
{
    private final UUID uuid;
    private String name;
    private final long registerTime;
    private long firstLoginTime;
    private long lastLoginTime;
    private boolean online;

    public PlayerData(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        this.registerTime = System.currentTimeMillis();
        this.firstLoginTime = 0;
        this.lastLoginTime = 0;
        this.online = false;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getRegisterTime() {
        return registerTime;
    }

    public long getFirstLoginTime() {
        return firstLoginTime;
    }

    public void setFirstLoginTime(long firstLoginTime) {
        this.firstLoginTime = firstLoginTime;
    }

    public long getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(long lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }
}
