package com.devara.chat.service;

import com.devara.chat.model.ChatGroup;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class GroupService {

    // In-memory storage for groups (use database in production)
    private final Map<String, ChatGroup> groups = new ConcurrentHashMap<>();

    /**
     * Create a new group
     */
    public ChatGroup createGroup(String name, String creator, List<String> initialMembers) {
        String groupId = UUID.randomUUID().toString().substring(0, 8);
        ChatGroup group = new ChatGroup(groupId, name, creator);
        group.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        // Add initial members
        if (initialMembers != null) {
            initialMembers.forEach(group::addMember);
        }
        
        groups.put(groupId, group);
        return group;
    }

    /**
     * Get a group by ID
     */
    public ChatGroup getGroup(String groupId) {
        return groups.get(groupId);
    }

    /**
     * Get all groups for a user
     */
    public List<ChatGroup> getGroupsForUser(String username) {
        return groups.values().stream()
                .filter(group -> group.isMember(username))
                .collect(Collectors.toList());
    }

    /**
     * Add members to a group
     */
    public ChatGroup addMembers(String groupId, List<String> members) {
        ChatGroup group = groups.get(groupId);
        if (group != null && members != null) {
            members.forEach(group::addMember);
        }
        return group;
    }

    /**
     * Remove a member from a group
     */
    public ChatGroup removeMember(String groupId, String username) {
        ChatGroup group = groups.get(groupId);
        if (group != null) {
            group.removeMember(username);
            // Delete group if no members left
            if (group.getMembers().isEmpty()) {
                groups.remove(groupId);
                return null;
            }
        }
        return group;
    }

    /**
     * Check if user is a member of the group
     */
    public boolean isMember(String groupId, String username) {
        ChatGroup group = groups.get(groupId);
        return group != null && group.isMember(username);
    }

    /**
     * Get all members of a group
     */
    public Set<String> getMembers(String groupId) {
        ChatGroup group = groups.get(groupId);
        return group != null ? group.getMembers() : Collections.emptySet();
    }

    /**
     * Delete a group
     */
    public void deleteGroup(String groupId) {
        groups.remove(groupId);
    }
}
