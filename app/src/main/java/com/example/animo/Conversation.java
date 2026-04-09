package com.example.animo;

import java.util.Map;

public class Conversation {
    private String id;
    private Map<String, Boolean> participants;
    private String lastMessage;
    private long lastMessageTime;
    private String lastMessageSender;
    private String otherUserName;
    private String lastMessageSenderName;
    private boolean hasNewMessage;
    private int unreadCount;
    private Map<String, Long> lastSeen;
    public Conversation() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Map<String, Boolean> getParticipants() { return participants; }
    public void setParticipants(Map<String, Boolean> participants) { this.participants = participants; }
    public boolean isHasNewMessage() {
        return hasNewMessage;
    }
    public String getLastMessageSenderName() {
        return lastMessageSenderName;
    }

    public void setLastMessageSenderName(String lastMessageSenderName) {
        this.lastMessageSenderName = lastMessageSenderName;
    }
    public void setHasNewMessage(boolean hasNewMessage) {
        this.hasNewMessage = hasNewMessage;
    }
    public Map<String, Long> getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(Map<String, Long> lastSeen) {
        this.lastSeen = lastSeen;
    }

    public long getLastSeenForUser(String userId) {
        return lastSeen != null && lastSeen.containsKey(userId) ? lastSeen.get(userId) : 0;
    }
    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }
    public int getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }
    public long getLastMessageTime() { return lastMessageTime; }
    public void setLastMessageTime(long lastMessageTime) { this.lastMessageTime = lastMessageTime; }

    public String getLastMessageSender() { return lastMessageSender; }
    public void setLastMessageSender(String lastMessageSender) { this.lastMessageSender = lastMessageSender; }

    public String getOtherUserName() { return otherUserName; }
    public void setOtherUserName(String otherUserName) { this.otherUserName = otherUserName; }
}