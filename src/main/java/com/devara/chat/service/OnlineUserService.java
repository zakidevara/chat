package com.devara.chat.service;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OnlineUserService {

    // Thread-safe set of online usernames
    private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();

    /**
     * Add a user to online list
     */
    public void addUser(String username) {
        if (username != null && !username.isBlank()) {
            onlineUsers.add(username);
        }
    }

    /**
     * Remove a user from online list
     */
    public void removeUser(String username) {
        if (username != null) {
            onlineUsers.remove(username);
        }
    }

    /**
     * Check if user is online
     */
    public boolean isOnline(String username) {
        return onlineUsers.contains(username);
    }

    /**
     * Get all online users
     */
    public Set<String> getOnlineUsers() {
        return Collections.unmodifiableSet(onlineUsers);
    }

    /**
     * Get count of online users
     */
    public int getOnlineCount() {
        return onlineUsers.size();
    }
}
