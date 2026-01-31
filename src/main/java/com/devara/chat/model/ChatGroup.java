package com.devara.chat.model;

import java.util.HashSet;
import java.util.Set;

public class ChatGroup {
    private String id;
    private String name;
    private String creator;
    private Set<String> members;
    private String createdAt;

    public ChatGroup() {
        this.members = new HashSet<>();
    }

    public ChatGroup(String id, String name, String creator) {
        this.id = id;
        this.name = name;
        this.creator = creator;
        this.members = new HashSet<>();
        this.members.add(creator);
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public Set<String> getMembers() {
        return members;
    }

    public void setMembers(Set<String> members) {
        this.members = members;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void addMember(String username) {
        this.members.add(username);
    }

    public void removeMember(String username) {
        this.members.remove(username);
    }

    public boolean isMember(String username) {
        return this.members.contains(username);
    }
}
