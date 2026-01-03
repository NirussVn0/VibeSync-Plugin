package com.sabisync.core.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Domain entity representing a group of synchronized players.
 */
public class PlayerGroup {
    private final UUID id;
    private String name;
    private final Set<UUID> members;
    private GroupSettings settings;
    
    public PlayerGroup(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.members = new HashSet<>();
        this.settings = GroupSettings.DEFAULT;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<UUID> getMembers() {
        return Collections.unmodifiableSet(members);
    }

    public void addMember(UUID playerId) {
        members.add(playerId);
    }

    public void removeMember(UUID playerId) {
        members.remove(playerId);
    }
    
    public boolean hasMember(UUID playerId) {
        return members.contains(playerId);
    }

    public GroupSettings getSettings() {
        return settings;
    }

    public void setSettings(GroupSettings settings) {
        this.settings = settings;
    }
}
