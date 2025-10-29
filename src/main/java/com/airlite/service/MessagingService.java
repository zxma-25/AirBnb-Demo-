package com.airlite.service;

import com.airlite.model.Message;
import com.airlite.persistence.DataStore;

import java.util.List;
import java.util.Objects;

public class MessagingService {
    private final DataStore dataStore;

    public MessagingService(DataStore dataStore) { this.dataStore = dataStore; }

    public Message send(String fromUserId, String toUserId, String content) {
        Objects.requireNonNull(fromUserId);
        Objects.requireNonNull(toUserId);
        if (content == null || content.isBlank()) throw new IllegalArgumentException("Message cannot be blank");
        Message m = Message.create(fromUserId, toUserId, content.trim());
        dataStore.upsertMessage(m);
        return m;
    }

    public List<Message> conversation(String userA, String userB) {
        return dataStore.conversation(userA, userB);
    }
}
