package cn.dawnstring.myterritory.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TerritoryTeam {

    private final String name;
    private UUID leaderUuid;
    private final Map<UUID, TeamRole> members;

    public TerritoryTeam(String name, UUID leaderUuid) {
        this.name = name;
        this.leaderUuid = leaderUuid;
        this.members = new HashMap<>();
        this.members.put(leaderUuid, TeamRole.LEADER);
    }

    public String getName() {
        return name;
    }

    public UUID getLeaderUuid() {
        return leaderUuid;
    }

    public void setLeaderUuid(UUID leaderUuid) {
        this.leaderUuid = leaderUuid;
    }

    public Set<UUID> getMembers() {
        return Collections.unmodifiableSet(members.keySet());
    }

    public Map<UUID, TeamRole> getMembersWithRoles() {
        return Collections.unmodifiableMap(members);
    }

    public TeamRole getRole(UUID uuid) {
        return members.get(uuid);
    }

    public boolean addMember(UUID uuid, TeamRole role) {
        if (members.containsKey(uuid)) {
            return false;
        }
        members.put(uuid, role);
        return true;
    }

    public boolean removeMember(UUID uuid) {
        if (uuid.equals(leaderUuid)) {
            return false;
        }
        return members.remove(uuid) != null;
    }

    public boolean setRole(UUID uuid, TeamRole role) {
        if (!members.containsKey(uuid)) {
            return false;
        }
        if (uuid.equals(leaderUuid) && role != TeamRole.LEADER) {
            return false;
        }
        members.put(uuid, role);
        return true;
    }

    public boolean isMember(UUID uuid) {
        return members.containsKey(uuid);
    }

    public boolean canManage(UUID uuid) {
        TeamRole role = members.get(uuid);
        return role != null && role.canManage();
    }

    public boolean canKick(UUID uuid) {
        TeamRole role = members.get(uuid);
        return role != null && role.canKick();
    }

    public int getMemberCount() {
        return members.size();
    }

    public enum TeamRole {
        LEADER(3, "Leader"),
        OP(2, "Op"),
        MATE(1, "Mate");

        private final int level;
        private final String displayName;

        TeamRole(int level, String displayName) {
            this.level = level;
            this.displayName = displayName;
        }

        public int getLevel() {
            return level;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean canManage() {
            return this == LEADER || this == OP;
        }

        public boolean canKick() {
            return this == LEADER || this == OP;
        }

        public boolean isAtLeast(TeamRole other) {
            return this.level >= other.level;
        }
    }
}