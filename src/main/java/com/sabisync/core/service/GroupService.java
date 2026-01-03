package com.sabisync.core.service;

import com.sabisync.core.model.PlayerGroup;
import com.sabisync.infrastructure.repository.GroupRepository;
import org.bukkit.entity.Player;
import java.util.UUID;

public class GroupService {
    private final GroupRepository groupRepository;

    public GroupService(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    public PlayerGroup createGroup(String name, Player creator) {
        if (groupRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Group with name " + name + " already exists.");
        }
        if (groupRepository.findByPlayerId(creator.getUniqueId()).isPresent()) {
             throw new IllegalArgumentException("You are already in a group.");
        }

        PlayerGroup group = new PlayerGroup(name);
        group.addMember(creator.getUniqueId());
        groupRepository.save(group);
        return group;
    }

    public void joinGroup(Player player, String groupName) {
        if (groupRepository.findByPlayerId(player.getUniqueId()).isPresent()) {
            throw new IllegalArgumentException("You are already in a group.");
        }
        PlayerGroup group = groupRepository.findByName(groupName)
            .orElseThrow(() -> new IllegalArgumentException("Group not found."));
            
        group.addMember(player.getUniqueId());
        groupRepository.save(group); // Re-save to update index
    }

    public void leaveGroup(Player player) {
        PlayerGroup group = groupRepository.findByPlayerId(player.getUniqueId())
            .orElseThrow(() -> new IllegalArgumentException("You are not in a group."));
            
        group.removeMember(player.getUniqueId());
        groupRepository.removePlayerMapping(player.getUniqueId());
        
        if (group.getMembers().isEmpty()) {
            groupRepository.delete(group);
        } else {
            groupRepository.save(group);
        }
    }
    
    public PlayerGroup getGroup(Player player) {
        return groupRepository.findByPlayerId(player.getUniqueId()).orElse(null);
    }
}
