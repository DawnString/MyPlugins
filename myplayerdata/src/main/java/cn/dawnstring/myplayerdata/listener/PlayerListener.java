package cn.dawnstring.myplayerdata.listener;

import cn.dawnstring.myplayerdata.manager.PlayerDataManager;
import cn.dawnstring.myplayerdata.model.PlayerData;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    private final PlayerDataManager playerDataManager;

    public PlayerListener(PlayerDataManager playerDataManager) {
        this.playerDataManager = playerDataManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        PlayerData data = playerDataManager.getOrCreatePlayerData(
                event.getPlayer().getUniqueId(),
                event.getPlayer().getName()
        );

        long now = System.currentTimeMillis();
        if (data.getFirstLoginTime() == 0) {
            data.setFirstLoginTime(now);
        }
        data.setLastLoginTime(now);
        data.setOnline(true);

        playerDataManager.updatePlayerData(data);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        PlayerData data = playerDataManager.getPlayerData(event.getPlayer().getUniqueId());
        if (data != null) {
            data.setLastLoginTime(System.currentTimeMillis());
            data.setOnline(false);
            playerDataManager.updatePlayerData(data);
        }
    }
}
