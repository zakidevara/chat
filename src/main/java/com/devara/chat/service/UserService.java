package com.devara.chat.service;

import com.devara.chat.model.User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class UserService {

    // In-memory storage for users (use database in production)
    private final Map<String, User> users = new ConcurrentHashMap<>();

    /**
     * Register or get existing user
     */
    public User registerUser(String username) {
        return users.computeIfAbsent(username, User::new);
    }

    /**
     * Get user by username
     */
    public User getUser(String username) {
        return users.get(username);
    }

    /**
     * Get user or create if not exists
     */
    public User getOrCreateUser(String username) {
        return users.computeIfAbsent(username, User::new);
    }

    /**
     * Update user profile
     */
    public User updateProfile(String username, String displayName, String bio, String status, String profilePicture) {
        User user = users.get(username);
        if (user != null) {
            if (displayName != null && !displayName.isBlank()) {
                user.setDisplayName(displayName);
            }
            if (bio != null) {
                user.setBio(bio);
            }
            if (status != null) {
                user.setStatus(status);
            }
            if (profilePicture != null) {
                user.setProfilePicture(profilePicture);
            }
        }
        return user;
    }

    /**
     * Set user online status
     */
    public User setOnline(String username, boolean online) {
        User user = getOrCreateUser(username);
        user.setOnline(online);
        if (online) {
            user.setLastSeen(LocalDateTime.now());
        }
        return user;
    }

    /**
     * Get all online users
     */
    public List<User> getOnlineUsers() {
        return users.values().stream()
                .filter(User::isOnline)
                .collect(Collectors.toList());
    }

    /**
     * Get all users
     */
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    /**
     * Check if user exists
     */
    public boolean userExists(String username) {
        return users.containsKey(username);
    }

    /**
     * Delete user
     */
    public void deleteUser(String username) {
        users.remove(username);
    }

    /**
     * Get online user count
     */
    public long getOnlineCount() {
        return users.values().stream().filter(User::isOnline).count();
    }

    /**
     * Search users by username or display name
     */
    public List<User> searchUsers(String query) {
        String lowerQuery = query.toLowerCase();
        return users.values().stream()
                .filter(user -> 
                    user.getUsername().toLowerCase().contains(lowerQuery) ||
                    (user.getDisplayName() != null && user.getDisplayName().toLowerCase().contains(lowerQuery))
                )
                .collect(Collectors.toList());
    }
}
