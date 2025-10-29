package com.airlite.model;

import java.time.Instant;
import java.util.UUID;

public class User {
    private String id;
    private String username;
    private String email;
    private String passwordHash;
    private Role role;
    private Instant createdAt;

    public User() {}

    public static User create(String username, String email, String passwordHash, Role role) {
        User u = new User();
        u.id = UUID.randomUUID().toString();
        u.username = username;
        u.email = email;
        u.passwordHash = passwordHash;
        u.role = role;
        u.createdAt = Instant.now();
        return u;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public Instant getCreatedAt() { return createdAt; }

    public void setId(String id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setRole(Role role) { this.role = role; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
