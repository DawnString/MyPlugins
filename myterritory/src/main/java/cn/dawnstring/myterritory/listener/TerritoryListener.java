package cn.dawnstring.myterritory.listener;

import cn.dawnstring.myterritory.manager.TerritoryManager;
import cn.dawnstring.myterritory.manager.TeamManager;
import cn.dawnstring.myterritory.model.TerritoryChunk;
import cn.dawnstring.myterritory.model.TerritoryGroup;
import cn.dawnstring.myterritory.model.TerritoryTeam;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TerritoryListener implements Listener {

    private final TerritoryManager territoryManager;
    private final TeamManager teamManager;
    private final Map<UUID, String> playerLastChunk = new HashMap<>();

    public TerritoryListener(TerritoryManager territoryManager, TeamManager teamManager) {
        this.territoryManager = territoryManager;
        this.teamManager = teamManager;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        TerritoryChunk chunk = territoryManager.getChunk(
                player.getWorld().getName(),
                player.getLocation().getChunk().getX(),
                player.getLocation().getChunk().getZ()
        );

        if (chunk != null && !teamManager.canAccess(player.getUniqueId(), chunk.getOwnerUuid())) {
            event.setCancelled(true);
            player.sendMessage("§cYou cannot break blocks in someone else's territory!");
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        TerritoryChunk chunk = territoryManager.getChunk(
                player.getWorld().getName(),
                player.getLocation().getChunk().getX(),
                player.getLocation().getChunk().getZ()
        );

        if (chunk != null && !teamManager.canAccess(player.getUniqueId(), chunk.getOwnerUuid())) {
            event.setCancelled(true);
            player.sendMessage("§cYou cannot place blocks in someone else's territory!");
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() &&
            event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        String worldName = player.getWorld().getName();
        int chunkX = player.getLocation().getChunk().getX();
        int chunkZ = player.getLocation().getChunk().getZ();
        String currentChunkKey = worldName + "," + chunkX + "," + chunkZ;

        String lastChunkKey = playerLastChunk.get(uuid);
        if (currentChunkKey.equals(lastChunkKey)) {
            return;
        }

        playerLastChunk.put(uuid, currentChunkKey);

        TerritoryChunk chunk = territoryManager.getChunk(worldName, chunkX, chunkZ);
        if (chunk == null) {
            return;
        }

        UUID ownerUuid = chunk.getOwnerUuid();
        String ownerName = player.getServer().getOfflinePlayer(ownerUuid).getName();
        if (ownerName == null) {
            ownerName = "Unknown";
        }

        TerritoryTeam.TeamRole role = teamManager.getPlayerRole(uuid, ownerUuid);
        String roleName;
        if (role != null) {
            roleName = role.getDisplayName();
        } else {
            roleName = "访客";
        }

        TerritoryGroup group = territoryManager.getGroupByChunk(worldName, chunkX, chunkZ);
        String groupName = "";
        if (group != null) {
            groupName = group.getName() + "的";
        }

        String message = String.format("§e你正在以§6%s§e访问§a%s§e的§b%s§e领地§f(%d, %d)§e。",
                roleName, ownerName, groupName, chunkX, chunkZ);
        player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                net.md_5.bungee.api.chat.TextComponent.fromLegacyText(message));
    }
}