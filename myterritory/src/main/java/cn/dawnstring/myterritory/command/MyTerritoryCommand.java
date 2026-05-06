package cn.dawnstring.myterritory.command;

import cn.dawnstring.myterritory.MyTerritory;
import cn.dawnstring.myterritory.gui.TerritoryMenu;
import cn.dawnstring.myterritory.manager.TerritoryManager;
import cn.dawnstring.myterritory.manager.TerritoryPointManager;
import cn.dawnstring.myterritory.manager.TeamManager;
import cn.dawnstring.myterritory.manager.TeamInviteManager;
import cn.dawnstring.myterritory.model.TerritoryChunk;
import cn.dawnstring.myterritory.model.TerritoryGroup;
import cn.dawnstring.myterritory.model.TerritoryTeam;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class MyTerritoryCommand implements CommandExecutor, TabCompleter {

    private final MyTerritory plugin;
    private final TerritoryManager territoryManager;
    private final TerritoryPointManager territoryPointManager;
    private final TeamManager teamManager;
    private final TerritoryMenu territoryMenu;

    public MyTerritoryCommand(MyTerritory plugin, TerritoryManager territoryManager,
                              TerritoryPointManager territoryPointManager, TeamManager teamManager, TerritoryMenu territoryMenu) {
        this.plugin = plugin;
        this.territoryManager = territoryManager;
        this.territoryPointManager = territoryPointManager;
        this.teamManager = teamManager;
        this.territoryMenu = territoryMenu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cThis command can only be used by players!");
            return true;
        }

        if (args.length == 0) {
            territoryMenu.openMainMenu(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "help" -> handleHelp(player);
            case "chunk" -> handleChunk(player, args);
            case "group" -> handleGroup(player, args);
            case "team" -> handleTeam(player, args);
            default -> territoryMenu.openMainMenu(player);
        }

        return true;
    }

    private void handleHelp(Player player) {
        player.sendMessage("§6===== MyTerritory Help =====");
        player.sendMessage("§e/mt chunk add <x> <z> §7- Add a territory chunk");
        player.sendMessage("§e/mt chunk remove <x> <z> §7- Remove a territory chunk");
        player.sendMessage("§e/mt chunk list §7- List your territory chunks");
        player.sendMessage("§e/mt chunk transfer <x> <z> <player> §7- Transfer a chunk to another player");
        player.sendMessage("§e/mt group add <name> §7- Create a territory group");
        player.sendMessage("§e/mt group addChunk <group> <x> <z> §7- Add a chunk to a group");
        player.sendMessage("§e/mt group remove <name> §7- Remove a territory group");
        player.sendMessage("§e/mt group removeChunk <group> <x> <z> §7- Remove a chunk from a group");
        player.sendMessage("§e/mt group list §7- List your territory groups");
        player.sendMessage("§e/mt group transfer <group> <player> §7- Transfer a group to another player");
        player.sendMessage("§e/mt team create <name> §7- Create a team");
        player.sendMessage("§e/mt team invite <team> <player> §7- Invite a player to your team");
        player.sendMessage("§e/mt team accept <team> §7- Accept a team invitation");
        player.sendMessage("§e/mt team op <team> <player> §7- Set a player as Op (Leader only)");
        player.sendMessage("§e/mt team kick <team> <player> §7- Kick a player from team (Op+)");
        player.sendMessage("§e/mt team dismiss <team> <team> §7- Dismiss your team (Leader only)");
        player.sendMessage("§e/mt team transfer <team> <player> <player> §7- Transfer leadership (Leader only)");
        player.sendMessage("§e/mt team remove <team> <team> §7- Delete a team (Admin only)");
        player.sendMessage("§e/mt team list §7- List your teams and members");
        player.sendMessage("§e/mt §7- Open territory menu");
        player.sendMessage("§7Team Roles: Leader > Op > Mate");
    }

    private void handleChunk(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUsage: /mt chunk <add|remove|list|transfer> ...");
            return;
        }

        String action = args[1].toLowerCase();
        switch (action) {
            case "add" -> handleChunkAdd(player, args);
            case "remove" -> handleChunkRemove(player, args);
            case "list" -> handleChunkList(player);
            case "transfer" -> handleChunkTransfer(player, args);
            default -> player.sendMessage("§cUnknown chunk action: " + action);
        }
    }

    private void handleChunkAdd(Player player, String[] args) {
        if (args.length < 4) {
            player.sendMessage("§cUsage: /mt chunk add <x> <z>");
            return;
        }

        try {
            int chunkX = Integer.parseInt(args[2]);
            int chunkZ = Integer.parseInt(args[3]);
            String worldName = player.getWorld().getName();
            UUID uuid = player.getUniqueId();

            TerritoryChunk existing = territoryManager.getChunk(worldName, chunkX, chunkZ);
            if (existing != null) {
                player.sendMessage("§cThis chunk is already owned by someone!");
                return;
            }

            TerritoryChunk chunk = territoryManager.addChunk(worldName, chunkX, chunkZ, uuid);
            if (chunk != null) {
                player.sendMessage("§aSuccessfully added territory chunk at (" + chunkX + ", " + chunkZ + ")!");
            } else {
                player.sendMessage("§cFailed to add territory chunk!");
            }
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid coordinates! Please use numbers.");
        }
    }

    private void handleChunkRemove(Player player, String[] args) {
        if (args.length < 4) {
            player.sendMessage("§cUsage: /mt chunk remove <x> <z>");
            return;
        }

        try {
            int chunkX = Integer.parseInt(args[2]);
            int chunkZ = Integer.parseInt(args[3]);
            String worldName = player.getWorld().getName();
            UUID uuid = player.getUniqueId();

            if (territoryManager.removeChunk(worldName, chunkX, chunkZ, uuid)) {
                player.sendMessage("§aSuccessfully removed territory chunk at (" + chunkX + ", " + chunkZ + ")!");
            } else {
                player.sendMessage("§cFailed to remove territory chunk! Make sure you own it.");
            }
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid coordinates! Please use numbers.");
        }
    }

    private void handleChunkList(Player player) {
        UUID uuid = player.getUniqueId();
        Set<TerritoryChunk> chunks = territoryManager.getPlayerChunks(uuid);

        if (chunks.isEmpty()) {
            player.sendMessage("§7You don't have any territory chunks.");
            return;
        }

        player.sendMessage("§6===== Your Territory Chunks =====");
        for (TerritoryChunk chunk : chunks) {
            player.sendMessage("§e - World: " + chunk.getWorldName() + " X: " + chunk.getChunkX() + " Z: " + chunk.getChunkZ());
        }
    }

    private void handleChunkTransfer(Player player, String[] args) {
        if (args.length < 5) {
            player.sendMessage("§cUsage: /mt chunk transfer <x> <z> <player>");
            return;
        }

        try {
            int chunkX = Integer.parseInt(args[2]);
            int chunkZ = Integer.parseInt(args[3]);
            String targetName = args[4];
            String worldName = player.getWorld().getName();
            UUID fromUuid = player.getUniqueId();

            UUID toUuid = plugin.getPlayerDataAPI().getPlayerUuid(targetName);
            if (toUuid == null) {
                player.sendMessage("§cPlayer not found: " + targetName);
                return;
            }

            if (territoryManager.transferChunk(worldName, chunkX, chunkZ, fromUuid, toUuid)) {
                player.sendMessage("§aSuccessfully transferred chunk to " + targetName + "!");
                Player target = plugin.getServer().getPlayer(toUuid);
                if (target != null) {
                    target.sendMessage("§aYou received a territory chunk from " + player.getName() + "!");
                }
            } else {
                player.sendMessage("§cFailed to transfer chunk! Make sure you own it.");
            }
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid coordinates! Please use numbers.");
        }
    }

    private void handleGroup(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUsage: /mt group <add|remove|list|addChunk|removeChunk|transfer> ...");
            return;
        }

        String action = args[1].toLowerCase();
        switch (action) {
            case "add" -> handleGroupAdd(player, args);
            case "remove" -> handleGroupRemove(player, args);
            case "list" -> handleGroupList(player);
            case "addchunk" -> handleGroupAddChunk(player, args);
            case "removechunk" -> handleGroupRemoveChunk(player, args);
            case "transfer" -> handleGroupTransfer(player, args);
            default -> player.sendMessage("§cUnknown group action: " + action);
        }
    }

    private void handleGroupAdd(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("§cUsage: /mt group add <name>");
            return;
        }

        String groupName = args[2];
        UUID uuid = player.getUniqueId();

        TerritoryGroup group = territoryManager.addGroup(uuid, groupName);
        if (group != null) {
            player.sendMessage("§aSuccessfully created group: " + groupName + "!");
        } else {
            player.sendMessage("§cFailed to create group! Name may already exist.");
        }
    }

    private void handleGroupRemove(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("§cUsage: /mt group remove <name>");
            return;
        }

        String groupName = args[2];
        UUID uuid = player.getUniqueId();

        if (territoryManager.removeGroup(uuid, groupName)) {
            player.sendMessage("§aSuccessfully removed group: " + groupName + "!");
        } else {
            player.sendMessage("§cFailed to remove group! Make sure it exists.");
        }
    }

    private void handleGroupList(Player player) {
        UUID uuid = player.getUniqueId();
        Map<String, TerritoryGroup> groups = territoryManager.getPlayerGroups(uuid);

        if (groups.isEmpty()) {
            player.sendMessage("§7You don't have any territory groups.");
            return;
        }

        player.sendMessage("§6===== Your Territory Groups =====");
        for (TerritoryGroup group : groups.values()) {
            player.sendMessage("§e - " + group.getName() + " §7(" + group.getChunkCount() + " chunks)");
            for (TerritoryChunk chunk : group.getChunks()) {
                player.sendMessage("§7     X: " + chunk.getChunkX() + " Z: " + chunk.getChunkZ());
            }
        }
    }

    private void handleGroupAddChunk(Player player, String[] args) {
        if (args.length < 5) {
            player.sendMessage("§cUsage: /mt group addChunk <group> <x> <z>");
            return;
        }

        String groupName = args[2];
        try {
            int chunkX = Integer.parseInt(args[3]);
            int chunkZ = Integer.parseInt(args[4]);
            String worldName = player.getWorld().getName();
            UUID uuid = player.getUniqueId();

            if (territoryManager.addChunkToGroup(uuid, groupName, worldName, chunkX, chunkZ)) {
                player.sendMessage("§aSuccessfully added chunk to group " + groupName + "!");
            } else {
                player.sendMessage("§cFailed to add chunk to group! Check group name and chunk ownership.");
            }
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid coordinates! Please use numbers.");
        }
    }

    private void handleGroupRemoveChunk(Player player, String[] args) {
        if (args.length < 5) {
            player.sendMessage("§cUsage: /mt group removeChunk <group> <x> <z>");
            return;
        }

        String groupName = args[2];
        try {
            int chunkX = Integer.parseInt(args[3]);
            int chunkZ = Integer.parseInt(args[4]);
            String worldName = player.getWorld().getName();
            UUID uuid = player.getUniqueId();

            if (territoryManager.removeChunkFromGroup(uuid, groupName, worldName, chunkX, chunkZ)) {
                player.sendMessage("§aSuccessfully removed chunk from group " + groupName + "!");
            } else {
                player.sendMessage("§cFailed to remove chunk from group! Check group name.");
            }
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid coordinates! Please use numbers.");
        }
    }

    private void handleGroupTransfer(Player player, String[] args) {
        if (args.length < 4) {
            player.sendMessage("§cUsage: /mt group transfer <group> <player>");
            return;
        }

        String groupName = args[2];
        String targetName = args[3];
        UUID fromUuid = player.getUniqueId();

        UUID toUuid = plugin.getPlayerDataAPI().getPlayerUuid(targetName);
        if (toUuid == null) {
            player.sendMessage("§cPlayer not found: " + targetName);
            return;
        }

        if (territoryManager.transferGroup(fromUuid, toUuid, groupName)) {
            player.sendMessage("§aSuccessfully transferred group " + groupName + " to " + targetName + "!");
            Player target = plugin.getServer().getPlayer(toUuid);
            if (target != null) {
                target.sendMessage("§aYou received territory group " + groupName + " from " + player.getName() + "!");
            }
        } else {
            player.sendMessage("§cFailed to transfer group! Make sure you own it.");
        }
    }

    private void handleTeam(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUsage: /mt team <create|invite|accept|op|kick|dismiss|transfer|remove|list> ...");
            return;
        }

        String action = args[1].toLowerCase();
        switch (action) {
            case "create" -> handleTeamCreate(player, args);
            case "invite" -> handleTeamInvite(player, args);
            case "accept" -> handleTeamAccept(player, args);
            case "op" -> handleTeamOp(player, args);
            case "kick" -> handleTeamKick(player, args);
            case "dismiss" -> handleTeamDismiss(player, args);
            case "transfer" -> handleTeamTransfer(player, args);
            case "remove" -> handleTeamRemove(player, args);
            case "list" -> handleTeamList(player);
            default -> player.sendMessage("§cUnknown team action: " + action);
        }
    }

    private void handleTeamCreate(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("§cUsage: /mt team create <name>");
            return;
        }

        String teamName = args[2];
        UUID uuid = player.getUniqueId();

        if (teamManager.createTeam(uuid, teamName) != null) {
            player.sendMessage("§aSuccessfully created team: " + teamName + "!");
        } else {
            player.sendMessage("§cFailed to create team! Name may already exist.");
        }
    }

    private void handleTeamInvite(Player player, String[] args) {
        if (args.length < 4) {
            player.sendMessage("§cUsage: /mt team invite <team> <player>");
            return;
        }

        String teamName = args[2];
        String targetName = args[3];
        UUID inviterUuid = player.getUniqueId();

        UUID targetUuid = plugin.getPlayerDataAPI().getPlayerUuid(targetName);
        if (targetUuid == null) {
            player.sendMessage("§cPlayer not found: " + targetName);
            return;
        }

        if (teamManager.invitePlayer(inviterUuid, teamName, targetUuid)) {
            player.sendMessage("§aSuccessfully invited " + targetName + " to team " + teamName + "!");
            Player target = plugin.getServer().getPlayer(targetUuid);
            if (target != null) {
                target.sendMessage("§eYou have been invited to team " + teamName + " by " + player.getName() + "!");
                target.sendMessage("§eUse /mt team accept " + teamName + " to join.");
            }
        } else {
            player.sendMessage("§cFailed to invite player! Check team name and your permissions.");
        }
    }

    private void handleTeamAccept(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("§cUsage: /mt team accept <team>");
            return;
        }

        String teamName = args[2];
        UUID targetUuid = player.getUniqueId();

        TeamInviteManager.TeamInvite invite = teamManager.getInvite(targetUuid);
        if (invite == null) {
            player.sendMessage("§cYou don't have any pending invitations!");
            return;
        }

        if (!invite.team().getName().equalsIgnoreCase(teamName)) {
            player.sendMessage("§cNo invitation from team: " + teamName);
            return;
        }

        if (teamManager.acceptInvite(targetUuid)) {
            player.sendMessage("§aYou have joined team " + teamName + "!");
            Player inviter = plugin.getServer().getPlayer(invite.inviterUuid());
            if (inviter != null) {
                inviter.sendMessage("§a" + player.getName() + " has accepted your invitation to team " + teamName + "!");
            }
        } else {
            player.sendMessage("§cFailed to accept invitation!");
        }
    }

    private void handleTeamOp(Player player, String[] args) {
        if (args.length < 4) {
            player.sendMessage("§cUsage: /mt team op <team> <player>");
            return;
        }

        String teamName = args[2];
        String targetName = args[3];
        UUID leaderUuid = player.getUniqueId();

        UUID targetUuid = plugin.getPlayerDataAPI().getPlayerUuid(targetName);
        if (targetUuid == null) {
            player.sendMessage("§cPlayer not found: " + targetName);
            return;
        }

        if (teamManager.setOp(leaderUuid, teamName, targetUuid)) {
            player.sendMessage("§aSuccessfully set " + targetName + " as Op in team " + teamName + "!");
            Player target = plugin.getServer().getPlayer(targetUuid);
            if (target != null) {
                target.sendMessage("§aYou have been promoted to Op in team " + teamName + "!");
            }
        } else {
            player.sendMessage("§cFailed to set Op! Make sure you are the Leader and the player is a member.");
        }
    }

    private void handleTeamKick(Player player, String[] args) {
        if (args.length < 4) {
            player.sendMessage("§cUsage: /mt team kick <team> <player>");
            return;
        }

        String teamName = args[2];
        String targetName = args[3];
        UUID requesterUuid = player.getUniqueId();

        UUID targetUuid = plugin.getPlayerDataAPI().getPlayerUuid(targetName);
        if (targetUuid == null) {
            player.sendMessage("§cPlayer not found: " + targetName);
            return;
        }

        if (teamManager.kickPlayer(requesterUuid, teamName, targetUuid)) {
            player.sendMessage("§aSuccessfully kicked " + targetName + " from team " + teamName + "!");
            Player target = plugin.getServer().getPlayer(targetUuid);
            if (target != null) {
                target.sendMessage("§cYou have been kicked from team " + teamName + "!");
            }
        } else {
            player.sendMessage("§cFailed to kick player! Check your permissions and the player's role.");
        }
    }

    private void handleTeamDismiss(Player player, String[] args) {
        if (args.length < 4) {
            player.sendMessage("§cUsage: /mt team dismiss <team> <team>");
            return;
        }

        String teamName = args[2];
        String confirmation = args[3];
        UUID leaderUuid = player.getUniqueId();

        if (!teamName.equals(confirmation)) {
            player.sendMessage("§cTeam names don't match! Please type the team name twice to confirm.");
            return;
        }

        if (teamManager.removeTeam(leaderUuid, teamName)) {
            player.sendMessage("§aSuccessfully dismissed team: " + teamName + "!");
        } else {
            player.sendMessage("§cFailed to dismiss team! Make sure you are the Leader.");
        }
    }

    private void handleTeamTransfer(Player player, String[] args) {
        if (args.length < 5) {
            player.sendMessage("§cUsage: /mt team transfer <team> <player> <player>");
            return;
        }

        String teamName = args[2];
        String targetName = args[3];
        String confirmation = args[4];
        UUID currentLeaderUuid = player.getUniqueId();

        if (!targetName.equals(confirmation)) {
            player.sendMessage("§cPlayer names don't match! Please type the player name twice to confirm.");
            return;
        }

        UUID newLeaderUuid = plugin.getPlayerDataAPI().getPlayerUuid(targetName);
        if (newLeaderUuid == null) {
            player.sendMessage("§cPlayer not found: " + targetName);
            return;
        }

        if (teamManager.transferLeadership(currentLeaderUuid, teamName, newLeaderUuid)) {
            player.sendMessage("§aSuccessfully transferred leadership of team " + teamName + " to " + targetName + "!");
            Player newLeader = plugin.getServer().getPlayer(newLeaderUuid);
            if (newLeader != null) {
                newLeader.sendMessage("§aYou are now the Leader of team " + teamName + "!");
            }
        } else {
            player.sendMessage("§cFailed to transfer leadership! Make sure you are the Leader and the player is a member.");
        }
    }

    private void handleTeamRemove(Player player, String[] args) {
        if (!player.hasPermission("myterritory.admin")) {
            player.sendMessage("§cYou don't have permission to use this command!");
            return;
        }

        if (args.length < 4) {
            player.sendMessage("§cUsage: /mt team remove <team> <team>");
            return;
        }

        String teamName = args[2];
        String confirmation = args[3];

        if (!teamName.equals(confirmation)) {
            player.sendMessage("§cTeam names don't match! Please type the team name twice to confirm.");
            return;
        }

        if (teamManager.adminRemoveTeam(teamName)) {
            player.sendMessage("§aSuccessfully removed team: " + teamName + "!");
        } else {
            player.sendMessage("§cFailed to remove team! Team not found.");
        }
    }

    private void handleTeamList(Player player) {
        UUID uuid = player.getUniqueId();
        Map<String, TerritoryTeam> teams = teamManager.getPlayerTeams(uuid);

        if (teams.isEmpty()) {
            player.sendMessage("§7You don't have any teams.");
            return;
        }

        player.sendMessage("§6===== Your Teams =====");
        for (TerritoryTeam team : teams.values()) {
            player.sendMessage("§e - " + team.getName() + " §7(" + team.getMemberCount() + " members)");
            for (Map.Entry<UUID, TerritoryTeam.TeamRole> entry : team.getMembersWithRoles().entrySet()) {
                String name = plugin.getPlayerDataAPI().getPlayerName(entry.getKey());
                if (name == null) name = entry.getKey().toString();
                String role = entry.getValue().getDisplayName();
                player.sendMessage("§7     " + name + " §8[" + role + "]");
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return Collections.emptyList();

        if (args.length == 1) {
            return Arrays.asList("help", "chunk", "group", "team").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("chunk")) {
                return Arrays.asList("add", "remove", "list", "transfer").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            } else if (sub.equals("group")) {
                return Arrays.asList("add", "remove", "list", "addChunk", "removeChunk", "transfer").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            } else if (sub.equals("team")) {
                return Arrays.asList("create", "invite", "accept", "op", "kick", "dismiss", "transfer", "remove", "list").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }

        if (args.length == 3) {
            String sub = args[0].toLowerCase();
            String action = args[1].toLowerCase();
            if (sub.equals("group") && (action.equals("addchunk") || action.equals("removechunk") || action.equals("remove") || action.equals("transfer"))) {
                Player player = (Player) sender;
                return new ArrayList<>(territoryManager.getPlayerGroups(player.getUniqueId()).keySet()).stream()
                        .filter(s -> s.toLowerCase().startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            } else if (sub.equals("team") && (action.equals("invite") || action.equals("op") || action.equals("kick") || action.equals("dismiss") || action.equals("transfer") || action.equals("remove"))) {
                Player player = (Player) sender;
                return new ArrayList<>(teamManager.getPlayerTeams(player.getUniqueId()).keySet()).stream()
                        .filter(s -> s.toLowerCase().startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            } else if (sub.equals("chunk") && (action.equals("add") || action.equals("remove"))) {
                Player player = (Player) sender;
                int currentChunkX = player.getLocation().getChunk().getX();
                return Arrays.asList(String.valueOf(currentChunkX)).stream()
                        .filter(s -> s.startsWith(args[2]))
                        .collect(Collectors.toList());
            }
        }

        if (args.length == 4) {
            String sub = args[0].toLowerCase();
            String action = args[1].toLowerCase();
            if (sub.equals("team") && (action.equals("invite") || action.equals("op") || action.equals("kick"))) {
                return plugin.getServer().getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(s -> s.toLowerCase().startsWith(args[3].toLowerCase()))
                        .collect(Collectors.toList());
            } else if (sub.equals("team") && (action.equals("dismiss") || action.equals("remove"))) {
                Player player = (Player) sender;
                return new ArrayList<>(teamManager.getPlayerTeams(player.getUniqueId()).keySet()).stream()
                        .filter(s -> s.toLowerCase().startsWith(args[3].toLowerCase()))
                        .collect(Collectors.toList());
            } else if (sub.equals("chunk") && (action.equals("add") || action.equals("remove"))) {
                Player player = (Player) sender;
                int currentChunkZ = player.getLocation().getChunk().getZ();
                return Arrays.asList(String.valueOf(currentChunkZ)).stream()
                        .filter(s -> s.startsWith(args[3]))
                        .collect(Collectors.toList());
            } else if (sub.equals("group") && (action.equals("addchunk") || action.equals("removechunk"))) {
                Player player = (Player) sender;
                int currentChunkX = player.getLocation().getChunk().getX();
                return Arrays.asList(String.valueOf(currentChunkX)).stream()
                        .filter(s -> s.startsWith(args[3]))
                        .collect(Collectors.toList());
            }
        }

        if (args.length == 5) {
            String sub = args[0].toLowerCase();
            String action = args[1].toLowerCase();
            if ((sub.equals("chunk") && action.equals("transfer")) || (sub.equals("group") && action.equals("transfer")) || (sub.equals("team") && action.equals("transfer"))) {
                return plugin.getServer().getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(s -> s.toLowerCase().startsWith(args[4].toLowerCase()))
                        .collect(Collectors.toList());
            } else if (sub.equals("group") && (action.equals("addchunk") || action.equals("removechunk"))) {
                Player player = (Player) sender;
                int currentChunkZ = player.getLocation().getChunk().getZ();
                return Arrays.asList(String.valueOf(currentChunkZ)).stream()
                        .filter(s -> s.startsWith(args[4]))
                        .collect(Collectors.toList());
            }
        }

        return Collections.emptyList();
    }
}