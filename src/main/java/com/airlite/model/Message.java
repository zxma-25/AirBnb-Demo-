package com.airlite.model;

import java.time.Instant;
import java.util.UUID;

public class Message {
    private String id;
    private String fromUserId;
    private String toUserId;
    private String content;
    private Instant sentAt;

    public Message() {}

    public static Message create(String fromUserId, String toUserId, String content) {
        Message m = new Message();
        m.id = UUID.randomUUID().toString();
        m.fromUserId = fromUserId;
        m.toUserId = toUserId;
        m.content = content;
        m.sentAt = Instant.now();
        return m;
    }

    public String getId() { return id; }
    public String getFromUserId() { return fromUserId; }
    public String getToUserId() { return toUserId; }
    public String getContent() { return content; }
    public Instant getSentAt() { return sentAt; }

    public void setId(String id) { this.id = id; }
    public void setFromUserId(String fromUserId) { this.fromUserId = fromUserId; }
    public void setToUserId(String toUserId) { this.toUserId = toUserId; }
    public void setContent(String content) { this.content = content; }
    public void setSentAt(Instant sentAt) { this.sentAt = sentAt; }
}
