package com.devara.chat.controller;

import com.devara.chat.dto.UserProfileRequest;
import com.devara.chat.model.ChatGroup;
import com.devara.chat.model.ChatMessage;
import com.devara.chat.model.GroupMessage;
import com.devara.chat.model.User;
import com.devara.chat.service.GroupService;
import com.devara.chat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private GroupService groupService;

    @Autowired
    private UserService userService;

    /**
     * Handle public messages - broadcasts to all subscribers
     */
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
        chatMessage.setTimestamp(getCurrentTimestamp());
        chatMessage.setType(ChatMessage.MessageType.CHAT);
        return chatMessage;
    }

    /**
     * Handle user joining - broadcasts to all subscribers and tracks online users
     */
    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage) {
        chatMessage.setTimestamp(getCurrentTimestamp());
        
        if (chatMessage.getType() == ChatMessage.MessageType.JOIN || 
            "JOIN".equals(String.valueOf(chatMessage.getType()))) {
            chatMessage.setType(ChatMessage.MessageType.JOIN);
            userService.setOnline(chatMessage.getSender(), true);
        } else if (chatMessage.getType() == ChatMessage.MessageType.LEAVE ||
                   "LEAVE".equals(String.valueOf(chatMessage.getType()))) {
            chatMessage.setType(ChatMessage.MessageType.LEAVE);
            userService.setOnline(chatMessage.getSender(), false);
        }
        
        return chatMessage;
    }

    /**
     * Handle private messages - sends to user-specific topics
     */
    @MessageMapping("/chat.sendPrivateMessage")
    public void sendPrivateMessage(@Payload ChatMessage chatMessage) {
        chatMessage.setTimestamp(getCurrentTimestamp());
        chatMessage.setType(ChatMessage.MessageType.PRIVATE);
        
        String recipient = chatMessage.getRecipient();
        String sender = chatMessage.getSender();
        
        // Send to recipient's private topic
        messagingTemplate.convertAndSend("/topic/private." + recipient, chatMessage);
        
        // Also send to sender's private topic so they see their own message
        messagingTemplate.convertAndSend("/topic/private." + sender, chatMessage);
    }

    // ==================== USER REST ENDPOINTS ====================

    /**
     * REST endpoint to get online users
     */
    @GetMapping("/api/users/online")
    @ResponseBody
    public List<User> getOnlineUsers() {
        return userService.getOnlineUsers();
    }

    /**
     * REST endpoint to get user profile
     */
    @GetMapping("/api/users/{username}")
    @ResponseBody
    public User getUserProfile(@PathVariable String username) {
        return userService.getUser(username);
    }

    /**
     * REST endpoint to update user profile
     */
    @PutMapping("/api/users/{username}")
    @ResponseBody
    public User updateUserProfile(@PathVariable String username, @RequestBody UserProfileRequest request) {
        return userService.updateProfile(
                username,
                request.getDisplayName(),
                request.getBio(),
                request.getStatus(),
                request.getProfilePicture()
        );
    }

    /**
     * REST endpoint to search users
     */
    @GetMapping("/api/users/search")
    @ResponseBody
    public List<User> searchUsers(@RequestParam String q) {
        return userService.searchUsers(q);
    }

    /**
     * REST endpoint to get all users
     */
    @GetMapping("/api/users")
    @ResponseBody
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // ==================== GROUP ENDPOINTS ====================

    /**
     * Handle group operations (create, add members, send message)
     */
    @MessageMapping("/chat.group")
    public void handleGroupMessage(@Payload GroupMessage groupMessage) {
        groupMessage.setTimestamp(getCurrentTimestamp());
        String action = groupMessage.getAction();

        switch (action) {
            case "CREATE" -> handleCreateGroup(groupMessage);
            case "ADD_MEMBERS" -> handleAddMembers(groupMessage);
            case "REMOVE_MEMBER" -> handleRemoveMember(groupMessage);
            case "LEAVE" -> handleLeaveGroup(groupMessage);
            case "SEND_MESSAGE" -> handleGroupChatMessage(groupMessage);
        }
    }

    /**
     * Create a new group
     */
    private void handleCreateGroup(GroupMessage groupMessage) {
        ChatGroup group = groupService.createGroup(
                groupMessage.getGroupName(),
                groupMessage.getSender(),
                groupMessage.getMembers()
        );

        // Notify all members about the new group
        GroupMessage notification = new GroupMessage();
        notification.setAction("GROUP_CREATED");
        notification.setGroupId(group.getId());
        notification.setGroupName(group.getName());
        notification.setSender(groupMessage.getSender());
        notification.setTimestamp(getCurrentTimestamp());
        notification.setMembers(List.copyOf(group.getMembers()));

        for (String member : group.getMembers()) {
            messagingTemplate.convertAndSend("/topic/groups." + member, notification);
        }
    }

    /**
     * Add members to an existing group
     */
    private void handleAddMembers(GroupMessage groupMessage) {
        ChatGroup group = groupService.addMembers(
                groupMessage.getGroupId(),
                groupMessage.getMembers()
        );

        if (group != null) {
            GroupMessage notification = new GroupMessage();
            notification.setAction("MEMBERS_ADDED");
            notification.setGroupId(group.getId());
            notification.setGroupName(group.getName());
            notification.setSender(groupMessage.getSender());
            notification.setTimestamp(getCurrentTimestamp());
            notification.setMembers(List.copyOf(group.getMembers()));
            notification.setContent(String.join(", ", groupMessage.getMembers()) + " added to the group");

            // Notify all members (including new ones)
            for (String member : group.getMembers()) {
                messagingTemplate.convertAndSend("/topic/groups." + member, notification);
            }
        }
    }

    /**
     * Remove a member from group (by admin/creator)
     */
    private void handleRemoveMember(GroupMessage groupMessage) {
        String memberToRemove = groupMessage.getMembers().get(0);
        ChatGroup group = groupService.removeMember(groupMessage.getGroupId(), memberToRemove);

        GroupMessage notification = new GroupMessage();
        notification.setAction("MEMBER_REMOVED");
        notification.setGroupId(groupMessage.getGroupId());
        notification.setSender(groupMessage.getSender());
        notification.setTimestamp(getCurrentTimestamp());
        notification.setContent(memberToRemove + " was removed from the group");

        // Notify removed member
        messagingTemplate.convertAndSend("/topic/groups." + memberToRemove, notification);

        // Notify remaining members
        if (group != null) {
            notification.setMembers(List.copyOf(group.getMembers()));
            notification.setGroupName(group.getName());
            for (String member : group.getMembers()) {
                messagingTemplate.convertAndSend("/topic/groups." + member, notification);
            }
        }
    }

    /**
     * Handle user leaving a group
     */
    private void handleLeaveGroup(GroupMessage groupMessage) {
        ChatGroup group = groupService.removeMember(groupMessage.getGroupId(), groupMessage.getSender());

        GroupMessage notification = new GroupMessage();
        notification.setAction("MEMBER_LEFT");
        notification.setGroupId(groupMessage.getGroupId());
        notification.setSender(groupMessage.getSender());
        notification.setTimestamp(getCurrentTimestamp());
        notification.setContent(groupMessage.getSender() + " left the group");

        // Notify remaining members
        if (group != null) {
            notification.setMembers(List.copyOf(group.getMembers()));
            notification.setGroupName(group.getName());
            for (String member : group.getMembers()) {
                messagingTemplate.convertAndSend("/topic/groups." + member, notification);
            }
        }
    }

    /**
     * Handle sending message to group - only members receive it
     */
    private void handleGroupChatMessage(GroupMessage groupMessage) {
        String groupId = groupMessage.getGroupId();
        String sender = groupMessage.getSender();

        // Verify sender is a member
        if (!groupService.isMember(groupId, sender)) {
            return;
        }

        ChatGroup group = groupService.getGroup(groupId);
        if (group == null) return;

        groupMessage.setGroupName(group.getName());

        // Send to all group members via their personal topics
        for (String member : group.getMembers()) {
            messagingTemplate.convertAndSend("/topic/groups." + member, groupMessage);
        }
    }

    /**
     * REST endpoint to get user's groups
     */
    @GetMapping("/api/groups/{username}")
    @ResponseBody
    public List<ChatGroup> getUserGroups(@PathVariable String username) {
        return groupService.getGroupsForUser(username);
    }

    /**
     * REST endpoint to get group details
     */
    @GetMapping("/api/group/{groupId}")
    @ResponseBody
    public ChatGroup getGroup(@PathVariable String groupId) {
        return groupService.getGroup(groupId);
    }

    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}