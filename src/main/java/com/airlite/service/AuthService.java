package com.airlite.service;

import com.airlite.model.Role;
import com.airlite.model.User;
import com.airlite.persistence.DataStore;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Objects;

public class AuthService {
    private final DataStore dataStore;
    private User currentUser;

    public AuthService(DataStore dataStore) { this.dataStore = dataStore; }

    public User getCurrentUser() { return currentUser; }

    public boolean register(String username, String email, String password) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(email);
        Objects.requireNonNull(password);

        if (username.isBlank() || email.isBlank() || password.isBlank()) return false;
        if (dataStore.findUserByUsername(username) != null) return false;
        if (dataStore.findUserByEmail(email) != null) return false;

        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        User user = User.create(username.trim(), email.trim().toLowerCase(), hash, Role.USER);
        dataStore.upsertUser(user);
        return true;
    }

    public boolean login(String usernameOrEmail, String password) {
        Objects.requireNonNull(usernameOrEmail);
        Objects.requireNonNull(password);
        var user = dataStore.findUserByUsername(usernameOrEmail);
        if (user == null) user = dataStore.findUserByEmail(usernameOrEmail);
        if (user == null) return false;
        boolean ok = BCrypt.checkpw(password, user.getPasswordHash());
        if (ok) currentUser = user;
        return ok;
    }

    public void logout() { currentUser = null; }

    public boolean isAdmin() { return currentUser != null && currentUser.getRole() == Role.ADMIN; }

    public void seedAdminIfMissing() {
        // Minimal seeding; secure default admin with bcrypt-hashed password
        User existing = dataStore.findUserByUsername("admin");
        if (existing == null) {
            String hash = BCrypt.hashpw("admin123", BCrypt.gensalt(12));
            User admin = User.create("admin", "admin@airlite.local", hash, Role.ADMIN);
            dataStore.upsertUser(admin);
        }
    }
}
