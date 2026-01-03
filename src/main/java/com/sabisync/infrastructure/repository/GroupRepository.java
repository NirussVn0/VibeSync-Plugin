package com.sabisync.infrastructure.repository;

import com.sabisync.core.model.PlayerGroup;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class GroupRepository {
    private final Map<UUID, PlayerGroup> groupsById = new HashMap<>();
    private final Map<String, PlayerGroup> groupsByName = new HashMap<>();
    private final Map<UUID, UUID> playerGroupMap = new HashMap<>();

    public void save(PlayerGroup group) {
        groupsById.put(group.getId(), group);
        groupsByName.put(group.getName().toLowerCase(), group);
        for (UUID memberId : group.getMembers()) {
            playerGroupMap.put(memberId, group.getId());
        }
    }
    
    public void updateMemberIndex(PlayerGroup group) {
        for (UUID memberId : group.getMembers()) {
            playerGroupMap.put(memberId, group.getId());
        }
    }
    
    public void removePlayerMapping(UUID playerId) {
        playerGroupMap.remove(playerId);
    }

    public Optional<PlayerGroup> findById(UUID id) {
        return Optional.ofNullable(groupsById.get(id));
    }

    public Optional<PlayerGroup> findByName(String name) {
        return Optional.ofNullable(groupsByName.get(name.toLowerCase()));
    }

    public Optional<PlayerGroup> findByPlayerId(UUID playerId) {
        UUID groupId = playerGroupMap.get(playerId);
        if (groupId == null) return Optional.empty();
        return findById(groupId);
    }
    
    public void delete(PlayerGroup group) {
        groupsById.remove(group.getId());
        groupsByName.remove(group.getName().toLowerCase());
        for (UUID member : group.getMembers()) {
            playerGroupMap.remove(member);
        }
    }
}
