package cn.dawnstring.myterritory.manager;

import cn.dawnstring.myterritory.model.TerritoryTeam;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeamInviteManager {

    private final Map<UUID, TeamInvite> pendingInvites;

    public TeamInviteManager() {
        this.pendingInvites = new HashMap<>();
    }

    public boolean createInvite(UUID inviterUuid, UUID targetUuid, TerritoryTeam team) {
        if (pendingInvites.containsKey(targetUuid)) {
            return false;
        }
        pendingInvites.put(targetUuid, new TeamInvite(inviterUuid, team));
        return true;
    }

    public TeamInvite getInvite(UUID targetUuid) {
        return pendingInvites.get(targetUuid);
    }

    public boolean acceptInvite(UUID targetUuid) {
        TeamInvite invite = pendingInvites.remove(targetUuid);
        return invite != null;
    }

    public boolean declineInvite(UUID targetUuid) {
        return pendingInvites.remove(targetUuid) != null;
    }

    public void clearInvitesFrom(UUID inviterUuid) {
        pendingInvites.entrySet().removeIf(entry -> entry.getValue().inviterUuid().equals(inviterUuid));
    }

    public void clearInvitesFor(UUID targetUuid) {
        pendingInvites.remove(targetUuid);
    }

    public record TeamInvite(UUID inviterUuid, TerritoryTeam team) {
    }
}