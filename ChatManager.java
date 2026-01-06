package com.yourname.customchat;

import java.util.ArrayList;
import java.util.List;

public class ChatManager {
    private static final ChatManager INSTANCE = new ChatManager();
    private final List<ChatMessage> activeMessages = new ArrayList<>();
    private final List<ChatMessage> messageHistory = new ArrayList<>();

    public static ChatManager getInstance() {
        return INSTANCE;
    }

    public void addMessage(ChatMessage message) {
        activeMessages.add(message);
        messageHistory.add(message);
        System.out.println("Message added: " + message.getMessage() + " from " + message.getSender());
    }

    public void removeMessage(ChatMessage message) {
        activeMessages.remove(message);
    }

    public List<ChatMessage> getActiveMessages() {
        activeMessages.removeIf(ChatMessage::isExpired);
        return new ArrayList<>(activeMessages);
    }

    public List<ChatMessage> getMessageHistory() {
        return new ArrayList<>(messageHistory);
    }

    public void clearAll() {
        activeMessages.clear();
        messageHistory.clear();
        System.out.println("Chat history cleared");
    }

    public int getMessageCount() {
        return activeMessages.size();
    }

    public int getHistoryCount() {
        return messageHistory.size();
    }
}