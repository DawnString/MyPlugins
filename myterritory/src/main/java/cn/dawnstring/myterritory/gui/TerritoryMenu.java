package cn.dawnstring.myterritory.gui;

import cn.dawnstring.myterritory.MyTerritory;
import cn.dawnstring.myterritory.manager.TerritoryManager;
import cn.dawnstring.myterritory.model.TerritoryChunk;
import cn.dawnstring.myterritory.model.TerritoryGroup;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class TerritoryMenu implements Listener {

    private final MyTerritory plugin;
    private final TerritoryManager territoryManager;
    private final Map<UUID, Integer> playerPages = new HashMap<>();

    public TerritoryMenu(MyTerritory plugin, TerritoryManager territoryManager) {
        this.plugin = plugin;
        this.territoryManager = territoryManager;
    }

    public void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§6MyTerritory Menu");

        ItemStack chunkItem = createItem(Material.GRASS_BLOCK, "§aTerritory Chunks", "§7Click to manage your chunks");
        ItemStack groupItem = createItem(Material.CHEST, "§aTerritory Groups", "§7Click to manage your groups");
        ItemStack infoItem = createItem(Material.BOOK, "§eInformation", "§7View your territory info");

        inv.setItem(11, chunkItem);
        inv.setItem(13, infoItem);
        inv.setItem(15, groupItem);

        player.openInventory(inv);
    }

    public void openChunkMenu(Player player, int page) {
        UUID uuid = player.getUniqueId();
        Set<TerritoryChunk> chunks = territoryManager.getPlayerChunks(uuid);
        List<TerritoryChunk> chunkList = new ArrayList<>(chunks);

        playerPages.put(uuid, page);

        Inventory inv = Bukkit.createInventory(null, 54, "§6Your Territory Chunks - Page " + (page + 1));

        int startIndex = page * 45;
        int endIndex = Math.min(startIndex + 45, chunkList.size());

        for (int i = startIndex; i < endIndex; i++) {
            TerritoryChunk chunk = chunkList.get(i);
            ItemStack item = createItem(Material.GRASS_BLOCK,
                    "§aChunk (" + chunk.getChunkX() + ", " + chunk.getChunkZ() + ")",
                    "§7World: " + chunk.getWorldName(),
                    "§7Click to teleport");
            inv.setItem(i - startIndex, item);
        }

        if (page > 0) {
            inv.setItem(45, createItem(Material.ARROW, "§ePrevious Page"));
        }
        if (endIndex < chunkList.size()) {
            inv.setItem(53, createItem(Material.ARROW, "§eNext Page"));
        }

        inv.setItem(49, createItem(Material.BARRIER, "§cBack to Main Menu"));

        player.openInventory(inv);
    }

    public void openGroupMenu(Player player, int page) {
        UUID uuid = player.getUniqueId();
        Map<String, TerritoryGroup> groups = territoryManager.getPlayerGroups(uuid);
        List<TerritoryGroup> groupList = new ArrayList<>(groups.values());

        playerPages.put(uuid, page);

        Inventory inv = Bukkit.createInventory(null, 54, "§6Your Territory Groups - Page " + (page + 1));

        int startIndex = page * 45;
        int endIndex = Math.min(startIndex + 45, groupList.size());

        for (int i = startIndex; i < endIndex; i++) {
            TerritoryGroup group = groupList.get(i);
            ItemStack item = createItem(Material.CHEST,
                    "§a" + group.getName(),
                    "§7Chunks: " + group.getChunkCount(),
                    "§7Click to view chunks");
            inv.setItem(i - startIndex, item);
        }

        if (page > 0) {
            inv.setItem(45, createItem(Material.ARROW, "§ePrevious Page"));
        }
        if (endIndex < groupList.size()) {
            inv.setItem(53, createItem(Material.ARROW, "§eNext Page"));
        }

        inv.setItem(49, createItem(Material.BARRIER, "§cBack to Main Menu"));

        player.openInventory(inv);
    }

    public void openGroupDetailMenu(Player player, String groupName) {
        UUID uuid = player.getUniqueId();
        TerritoryGroup group = territoryManager.getGroup(uuid, groupName);
        if (group == null) return;

        Inventory inv = Bukkit.createInventory(null, 54, "§6Group: " + groupName);

        int slot = 0;
        for (TerritoryChunk chunk : group.getChunks()) {
            if (slot >= 45) break;
            ItemStack item = createItem(Material.GRASS_BLOCK,
                    "§aChunk (" + chunk.getChunkX() + ", " + chunk.getChunkZ() + ")",
                    "§7World: " + chunk.getWorldName());
            inv.setItem(slot++, item);
        }

        inv.setItem(49, createItem(Material.BARRIER, "§cBack to Groups"));

        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        event.setCancelled(true);

        if (title.equals("§6MyTerritory Menu")) {
            handleMainMenuClick(player, clicked);
        } else if (title.startsWith("§6Your Territory Chunks")) {
            handleChunkMenuClick(player, clicked, title);
        } else if (title.startsWith("§6Your Territory Groups")) {
            handleGroupMenuClick(player, clicked, title);
        } else if (title.startsWith("§6Group: ")) {
            handleGroupDetailClick(player, clicked, title);
        }
    }

    private void handleMainMenuClick(Player player, ItemStack clicked) {
        String name = clicked.getItemMeta().getDisplayName();
        if (name.equals("§aTerritory Chunks")) {
            openChunkMenu(player, 0);
        } else if (name.equals("§aTerritory Groups")) {
            openGroupMenu(player, 0);
        } else if (name.equals("§eInformation")) {
            showInfo(player);
        }
    }

    private void handleChunkMenuClick(Player player, ItemStack clicked, String title) {
        String name = clicked.getItemMeta().getDisplayName();
        UUID uuid = player.getUniqueId();
        int page = playerPages.getOrDefault(uuid, 0);

        if (name.equals("§ePrevious Page")) {
            openChunkMenu(player, page - 1);
        } else if (name.equals("§eNext Page")) {
            openChunkMenu(player, page + 1);
        } else if (name.equals("§cBack to Main Menu")) {
            openMainMenu(player);
        } else if (name.startsWith("§aChunk (")) {
            String coords = name.substring("§aChunk (".length(), name.length() - 1);
            String[] parts = coords.split(", ");
            int chunkX = Integer.parseInt(parts[0]);
            int chunkZ = Integer.parseInt(parts[1]);

            Set<TerritoryChunk> chunks = territoryManager.getPlayerChunks(uuid);
            for (TerritoryChunk chunk : chunks) {
                if (chunk.getChunkX() == chunkX && chunk.getChunkZ() == chunkZ) {
                    player.teleport(player.getWorld().getChunkAt(chunk.getChunkX(), chunk.getChunkZ()).getBlock(8, 64, 8).getLocation());
                    player.sendMessage("§aTeleported to chunk (" + chunkX + ", " + chunkZ + ")!");
                    break;
                }
            }
            player.closeInventory();
        }
    }

    private void handleGroupMenuClick(Player player, ItemStack clicked, String title) {
        String name = clicked.getItemMeta().getDisplayName();
        UUID uuid = player.getUniqueId();
        int page = playerPages.getOrDefault(uuid, 0);

        if (name.equals("§ePrevious Page")) {
            openGroupMenu(player, page - 1);
        } else if (name.equals("§eNext Page")) {
            openGroupMenu(player, page + 1);
        } else if (name.equals("§cBack to Main Menu")) {
            openMainMenu(player);
        } else if (name.startsWith("§a")) {
            String groupName = name.substring(2);
            openGroupDetailMenu(player, groupName);
        }
    }

    private void handleGroupDetailClick(Player player, ItemStack clicked, String title) {
        String name = clicked.getItemMeta().getDisplayName();
        if (name.equals("§cBack to Groups")) {
            openGroupMenu(player, 0);
        }
    }

    private void showInfo(Player player) {
        UUID uuid = player.getUniqueId();
        Set<TerritoryChunk> chunks = territoryManager.getPlayerChunks(uuid);
        Map<String, TerritoryGroup> groups = territoryManager.getPlayerGroups(uuid);

        player.sendMessage("§6===== Territory Info =====");
        player.sendMessage("§eTotal Chunks: §f" + chunks.size());
        player.sendMessage("§eTotal Groups: §f" + groups.size());
        player.closeInventory();
    }

    private ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        if (lore.length > 0) {
            meta.setLore(Arrays.asList(lore));
        }
        item.setItemMeta(meta);
        return item;
    }
}
