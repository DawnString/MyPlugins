package cn.dawnstring.myop.command;

import cn.dawnstring.myop.MyOp;
import cn.dawnstring.myop.manager.PermissionManager;
import cn.dawnstring.myop.permission.PermissionLevel;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class OpCommand implements CommandExecutor, TabCompleter {

    private final MyOp plugin;
    private final PermissionManager permissionManager;

    public OpCommand(MyOp plugin, PermissionManager permissionManager) {
        this.plugin = plugin;
        this.permissionManager = permissionManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String action = args[0].toLowerCase();

        switch (action) {
            case "set" -> handleSet(sender, args);
            case "get" -> handleGet(sender, args);
            case "list" -> handleList(sender);
            case "remove" -> handleRemove(sender, args);
            default -> sendHelp(sender);
        }

        return true;
    }

    private void handleSet(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("§cUsage: /myop set <player> <owner|admin|user|guest>");
            return;
        }

        String targetName = args[1];
        String levelName = args[2];

        PermissionLevel level = PermissionLevel.fromName(levelName);
        if (level == null) {
            sender.sendMessage("§cInvalid permission level! Use: owner, admin, user, guest");
            return;
        }

        UUID targetUuid = plugin.getPlayerDataAPI().getPlayerUuid(targetName);
        if (targetUuid == null) {
            sender.sendMessage("§cPlayer not found: " + targetName);
            return;
        }

        if (sender instanceof Player player) {
            PermissionLevel senderLevel = permissionManager.getPermission(player.getUniqueId());
            if (!senderLevel.isAtLeast(PermissionLevel.ADMIN)) {
                sender.sendMessage("§cYou don't have permission to set permissions!");
                return;
            }
            if (senderLevel.getLevel() <= level.getLevel() && !senderLevel.equals(PermissionLevel.OWNER)) {
                sender.sendMessage("§cYou cannot set a permission level equal to or higher than your own!");
                return;
            }
        }

        permissionManager.setPermission(targetUuid, level);
        sender.sendMessage("§aSet " + targetName + "'s permission to " + level.getDisplayName() + "!");
    }

    private void handleGet(CommandSender sender, String[] args) {
        if (args.length < 2) {
            if (sender instanceof Player player) {
                PermissionLevel level = permissionManager.getPermission(player.getUniqueId());
                sender.sendMessage("§eYour permission level: §f" + level.getDisplayName());
                return;
            }
            sender.sendMessage("§cUsage: /myop get <player>");
            return;
        }

        String targetName = args[1];
        UUID targetUuid = plugin.getPlayerDataAPI().getPlayerUuid(targetName);
        if (targetUuid == null) {
            sender.sendMessage("§cPlayer not found: " + targetName);
            return;
        }

        PermissionLevel level = permissionManager.getPermission(targetUuid);
        sender.sendMessage("§e" + targetName + "'s permission level: §f" + level.getDisplayName());
    }

    private void handleList(CommandSender sender) {
        Map<UUID, PermissionLevel> allPermissions = permissionManager.getAllPermissions();

        if (allPermissions.isEmpty()) {
            sender.sendMessage("§7No permissions have been set.");
            return;
        }

        sender.sendMessage("§6===== Permission List =====");
        for (Map.Entry<UUID, PermissionLevel> entry : allPermissions.entrySet()) {
            String name = plugin.getPlayerDataAPI().getPlayerName(entry.getKey());
            if (name == null) name = entry.getKey().toString();
            sender.sendMessage("§e" + name + " §7- §f" + entry.getValue().getDisplayName());
        }
    }

    private void handleRemove(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /myop remove <player>");
            return;
        }

        String targetName = args[1];
        UUID targetUuid = plugin.getPlayerDataAPI().getPlayerUuid(targetName);
        if (targetUuid == null) {
            sender.sendMessage("§cPlayer not found: " + targetName);
            return;
        }

        if (sender instanceof Player player) {
            PermissionLevel senderLevel = permissionManager.getPermission(player.getUniqueId());
            if (!senderLevel.isAtLeast(PermissionLevel.ADMIN)) {
                sender.sendMessage("§cYou don't have permission to remove permissions!");
                return;
            }
        }

        permissionManager.removePermission(targetUuid);
        sender.sendMessage("§aRemoved " + targetName + "'s permission (reset to Guest)!");
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6===== MyOp Help =====");
        sender.sendMessage("§e/myop set <player> <level> §7- Set a player's permission level");
        sender.sendMessage("§e/myop get [player] §7- Get a player's permission level");
        sender.sendMessage("§e/myop list §7- List all permission assignments");
        sender.sendMessage("§e/myop remove <player> §7- Remove a player's permission");
        sender.sendMessage("§7Permission levels: Owner > Admin > User > Guest");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("set", "get", "list", "remove").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String action = args[0].toLowerCase();
            if (action.equals("set") || action.equals("get") || action.equals("remove")) {
                return plugin.getServer().getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            return Arrays.asList("owner", "admin", "user", "guest").stream()
                    .filter(s -> s.startsWith(args[2].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }
}
