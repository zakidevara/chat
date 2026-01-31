package com.devara.chat.model;

import java.time.LocalDateTime;

public class User {
    private String username;
    private String displayName;
    private String bio;
    private String profilePicture;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime lastSeen;
    private boolean online;

    public User() {
        this.createdAt = LocalDateTime.now();
        this.lastSeen = LocalDateTime.now();
        this.online = false;
        this.status = "Hey there! I'm using Chat.";
    }

    public User(String username) {
        this();
        this.username = username;
        this.displayName = username;
    }

    public User(String username, String displayName, String bio) {
        this(username);
        this.displayName = displayName != null ? displayName : username;
        this.bio = bio;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(LocalDateTime lastSeen) {
        this.lastSeen = lastSeen;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
        if (!online) {
            this.lastSeen = LocalDateTime.now();
        }
    }

    /**
     * Get initials for avatar fallback
     */
    public String getInitials() {
        if (displayName == null || displayName.isBlank()) {
            return username != null ? username.substring(0, 1).toUpperCase() : "?";
        }
        String[] parts = displayName.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
        }
        return displayName.substring(0, Math.min(2, displayName.length())).toUpperCase();
    }
}
