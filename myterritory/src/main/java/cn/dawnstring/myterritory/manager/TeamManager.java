package cn.dawnstring.myterritory.manager;

import cn.dawnstring.myterritory.MyTerritory;
import cn.dawnstring.myterritory.model.TerritoryTeam;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class TeamManager {

    private final MyTerritory plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;
    private final TeamInviteManager inviteManager;

    private final Map<UUID, Map<String, TerritoryTeam>> playerTeams;

    public TeamManager(MyTerritory plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "teams.yml");
        this.inviteManager = new TeamInviteManager();
        this.playerTeams = new HashMap<>();
        load();
    }

    public void load() {
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create teams.yml!");
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        if (dataConfig.getConfigurationSection("teams") != null) {
            for (String ownerStr : dataConfig.getConfigurationSection("teams").getKeys(false)) {
                UUID leaderUuid = UUID.fromString(ownerStr);
                Map<String, TerritoryTeam> teams = new HashMap<>();
                playerTeams.put(leaderUuid, teams);

                for (String teamName : dataConfig.getConfigurationSection("teams." + ownerStr).getKeys(false)) {
                    TerritoryTeam team = new TerritoryTeam(teamName, leaderUuid);
                    
                    if (dataConfig.contains("teams." + ownerStr + "." + teamName + ".members")) {
                        for (String memberStr : dataConfig.getConfigurationSection("teams." + ownerStr + "." + teamName + ".members").getKeys(false)) {
                            try {
                                UUID memberUuid = UUID.fromString(memberStr);
                                String roleName = dataConfig.getString("teams." + ownerStr + "." + teamName + ".members." + memberStr);
                                TerritoryTeam.TeamRole role = TerritoryTeam.TeamRole.valueOf(roleName.toUpperCase());
                                if (!memberUuid.equals(leaderUuid)) {
                                    team.addMember(memberUuid, role);
                                }
                            } catch (IllegalArgumentException e) {
                                plugin.getLogger().warning("Invalid UUID or role in team " + teamName + ": " + memberStr);
                            }
                        }
                    }
                    teams.put(teamName, team);
                }
            }
        }
    }

    public void saveAll() {
        dataConfig.set("teams", null);

        for (Map.Entry<UUID, Map<String, TerritoryTeam>> playerEntry : playerTeams.entrySet()) {
            UUID leaderUuid = playerEntry.getKey();
            for (Map.Entry<String, TerritoryTeam> teamEntry : playerEntry.getValue().entrySet()) {
                TerritoryTeam team = teamEntry.getValue();
                for (Map.Entry<UUID, TerritoryTeam.TeamRole> memberEntry : team.getMembersWithRoles().entrySet()) {
                    UUID memberUuid = memberEntry.getKey();
                    TerritoryTeam.TeamRole role = memberEntry.getValue();
                    dataConfig.set("teams." + leaderUuid.toString() + "." + teamEntry.getKey() + ".members." + memberUuid.toString(), role.name());
                }
            }
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save teams.yml!");
            e.printStackTrace();
        }
    }

    public TerritoryTeam createTeam(UUID leaderUuid, String teamName) {
        Map<String, TerritoryTeam> teams = playerTeams.computeIfAbsent(leaderUuid, k -> new HashMap<>());
        if (teams.containsKey(teamName)) {
            return null;
        }
        TerritoryTeam team = new TerritoryTeam(teamName, leaderUuid);
        teams.put(teamName, team);
        saveAll();
        return team;
    }

    public boolean removeTeam(UUID leaderUuid, String teamName) {
        Map<String, TerritoryTeam> teams = playerTeams.get(leaderUuid);
        if (teams == null) return false;
        TerritoryTeam team = teams.get(teamName);
        if (team == null) return false;
        if (!team.getLeaderUuid().equals(leaderUuid)) return false;
        
        teams.remove(teamName);
        inviteManager.clearInvitesFrom(leaderUuid);
        saveAll();
        return true;
    }

    public boolean adminRemoveTeam(String teamName) {
        for (Map.Entry<UUID, Map<String, TerritoryTeam>> entry : playerTeams.entrySet()) {
            if (entry.getValue().remove(teamName) != null) {
                inviteManager.clearInvitesFrom(entry.getKey());
                saveAll();
                return true;
            }
        }
        return false;
    }

    public boolean invitePlayer(UUID inviterUuid, String teamName, UUID targetUuid) {
        Map<String, TerritoryTeam> teams = playerTeams.get(inviterUuid);
        if (teams == null) return false;
        TerritoryTeam team = teams.get(teamName);
        if (team == null) return false;
        if (!team.canManage(inviterUuid)) return false;

        return inviteManager.createInvite(inviterUuid, targetUuid, team);
    }

    public boolean acceptInvite(UUID targetUuid) {
        TeamInviteManager.TeamInvite invite = inviteManager.getInvite(targetUuid);
        if (invite == null) return false;

        TerritoryTeam team = invite.team();
        if (inviteManager.acceptInvite(targetUuid)) {
            team.addMember(targetUuid, TerritoryTeam.TeamRole.MATE);
            saveAll();
            return true;
        }
        return false;
    }

    public boolean declineInvite(UUID targetUuid) {
        return inviteManager.declineInvite(targetUuid);
    }

    public boolean setOp(UUID leaderUuid, String teamName, UUID targetUuid) {
        Map<String, TerritoryTeam> teams = playerTeams.get(leaderUuid);
        if (teams == null) return false;
        TerritoryTeam team = teams.get(teamName);
        if (team == null) return false;
        if (!team.getLeaderUuid().equals(leaderUuid)) return false;
        if (!team.isMember(targetUuid)) return false;

        boolean result = team.setRole(targetUuid, TerritoryTeam.TeamRole.OP);
        if (result) {
            saveAll();
        }
        return result;
    }

    public boolean kickPlayer(UUID requesterUuid, String teamName, UUID targetUuid) {
        Map<String, TerritoryTeam> teams = playerTeams.get(requesterUuid);
        if (teams == null) return false;
        TerritoryTeam team = teams.get(teamName);
        if (team == null) return false;
        if (!team.canKick(requesterUuid)) return false;

        TerritoryTeam.TeamRole requesterRole = team.getRole(requesterUuid);
        TerritoryTeam.TeamRole targetRole = team.getRole(targetUuid);
        
        if (targetRole != null && requesterRole.getLevel() <= targetRole.getLevel()) {
            return false;
        }

        boolean result = team.removeMember(targetUuid);
        if (result) {
            inviteManager.clearInvitesFor(targetUuid);
            saveAll();
        }
        return result;
    }

    public boolean transferLeadership(UUID currentLeaderUuid, String teamName, UUID newLeaderUuid) {
        Map<String, TerritoryTeam> teams = playerTeams.get(currentLeaderUuid);
        if (teams == null) return false;
        TerritoryTeam team = teams.get(teamName);
        if (team == null) return false;
        if (!team.getLeaderUuid().equals(currentLeaderUuid)) return false;
        if (!team.isMember(newLeaderUuid)) return false;

        team.setRole(currentLeaderUuid, TerritoryTeam.TeamRole.OP);
        team.setLeaderUuid(newLeaderUuid);
        team.setRole(newLeaderUuid, TerritoryTeam.TeamRole.LEADER);
        
        teams.remove(teamName);
        Map<String, TerritoryTeam> newTeams = playerTeams.computeIfAbsent(newLeaderUuid, k -> new HashMap<>());
        newTeams.put(teamName, team);
        
        saveAll();
        return true;
    }

    public Map<String, TerritoryTeam> getPlayerTeams(UUID uuid) {
        return playerTeams.getOrDefault(uuid, Collections.emptyMap());
    }

    public TerritoryTeam getTeam(UUID leaderUuid, String teamName) {
        Map<String, TerritoryTeam> teams = playerTeams.get(leaderUuid);
        return teams != null ? teams.get(teamName) : null;
    }

    public TeamInviteManager.TeamInvite getInvite(UUID targetUuid) {
        return inviteManager.getInvite(targetUuid);
    }

    public boolean canAccess(UUID playerUuid, UUID chunkOwnerUuid) {
        if (playerUuid.equals(chunkOwnerUuid)) {
            return true;
        }

        for (Map<String, TerritoryTeam> teams : playerTeams.values()) {
            for (TerritoryTeam team : teams.values()) {
                if (team.getLeaderUuid().equals(chunkOwnerUuid) && team.isMember(playerUuid)) {
                    return true;
                }
            }
        }
        return false;
    }

    public TerritoryTeam.TeamRole getPlayerRole(UUID playerUuid, UUID chunkOwnerUuid) {
        if (playerUuid.equals(chunkOwnerUuid)) {
            return TerritoryTeam.TeamRole.LEADER;
        }

        for (Map<String, TerritoryTeam> teams : playerTeams.values()) {
            for (TerritoryTeam team : teams.values()) {
                if (team.getLeaderUuid().equals(chunkOwnerUuid) && team.isMember(playerUuid)) {
                    return team.getRole(playerUuid);
                }
            }
        }
        return null;
    }
}