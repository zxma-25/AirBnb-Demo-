package com.airlite.persistence;

import com.airlite.model.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

public class DataStore {
    private final File file;
    private final ObjectMapper mapper;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Property> properties = new ConcurrentHashMap<>();
    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();
    private final Map<String, Review> reviews = new ConcurrentHashMap<>();
    private final Map<String, Message> messages = new ConcurrentHashMap<>();

    public DataStore(String path) {
        this.file = new File(path);
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    public void initialize() {
        lock.writeLock().lock();
        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            if (!file.exists()) {
                persist();
            } else {
                readFromDisk();
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void readFromDisk() {
        try {
            Map<String, Object> root = mapper.readValue(file, new TypeReference<>() {});
            readSection(root, "users", new TypeReference<List<User>>() {}, users);
            readSection(root, "properties", new TypeReference<List<Property>>() {}, properties);
            readSection(root, "bookings", new TypeReference<List<Booking>>() {}, bookings);
            readSection(root, "reviews", new TypeReference<List<Review>>() {}, reviews);
            readSection(root, "messages", new TypeReference<List<Message>>() {}, messages);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read datastore", e);
        }
    }

    private <T> void readSection(Map<String, Object> root, String key, TypeReference<List<T>> type, Map<String, T> target) {
        List<T> list = mapper.convertValue(root.getOrDefault(key, Collections.emptyList()), type);
        list.forEach(item -> {
            String id = switch (item) {
                case User u -> u.getId();
                case Property p -> p.getId();
                case Booking b -> b.getId();
                case Review r -> r.getId();
                case Message m -> m.getId();
                default -> null;
            };
            if (id != null) target.put(id, item);
        });
    }

    private void persist() {
        try {
            Map<String, Object> root = new ConcurrentHashMap<>();
            root.put("users", new ArrayList<>(users.values()));
            root.put("properties", new ArrayList<>(properties.values()));
            root.put("bookings", new ArrayList<>(bookings.values()));
            root.put("reviews", new ArrayList<>(reviews.values()));
            root.put("messages", new ArrayList<>(messages.values()));
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, root);
        } catch (IOException e) {
            throw new RuntimeException("Failed to persist datastore", e);
        }
    }

    public List<User> listUsers() {
        lock.readLock().lock();
        try { return new ArrayList<>(users.values()); }
        finally { lock.readLock().unlock(); }
    }

    public List<Property> listProperties() {
        lock.readLock().lock();
        try { return new ArrayList<>(properties.values()); }
        finally { lock.readLock().unlock(); }
    }

    public List<Booking> listBookings() {
        lock.readLock().lock();
        try { return new ArrayList<>(bookings.values()); }
        finally { lock.readLock().unlock(); }
    }

    public List<Review> listReviews() {
        lock.readLock().lock();
        try { return new ArrayList<>(reviews.values()); }
        finally { lock.readLock().unlock(); }
    }

    public List<Message> listMessages() {
        lock.readLock().lock();
        try { return new ArrayList<>(messages.values()); }
        finally { lock.readLock().unlock(); }
    }

    public void upsertUser(User user) {
        lock.writeLock().lock();
        try { users.put(user.getId(), user); persist(); }
        finally { lock.writeLock().unlock(); }
    }

    public void upsertProperty(Property property) {
        lock.writeLock().lock();
        try { properties.put(property.getId(), property); persist(); }
        finally { lock.writeLock().unlock(); }
    }

    public void upsertBooking(Booking booking) {
        lock.writeLock().lock();
        try { bookings.put(booking.getId(), booking); persist(); }
        finally { lock.writeLock().unlock(); }
    }

    public void upsertReview(Review review) {
        lock.writeLock().lock();
        try { reviews.put(review.getId(), review); persist(); }
        finally { lock.writeLock().unlock(); }
    }

    public void upsertMessage(Message message) {
        lock.writeLock().lock();
        try { messages.put(message.getId(), message); persist(); }
        finally { lock.writeLock().unlock(); }
    }

    public User findUserByUsername(String username) {
        lock.readLock().lock();
        try {
            return users.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst().orElse(null);
        } finally { lock.readLock().unlock(); }
    }

    public User findUserByEmail(String email) {
        lock.readLock().lock();
        try {
            return users.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst().orElse(null);
        } finally { lock.readLock().unlock(); }
    }

    public Property getPropertyById(String id) {
        lock.readLock().lock();
        try { return properties.get(id); }
        finally { lock.readLock().unlock(); }
    }

    public List<Property> searchProperties(String query) {
        lock.readLock().lock();
        try {
            String q = query == null ? "" : query.toLowerCase();
            return properties.values().stream()
                    .filter(p -> (p.getTitle()+" "+p.getDescription()+" "+p.getLocation()).toLowerCase().contains(q))
                    .sorted((a,b) -> a.getTitle().compareToIgnoreCase(b.getTitle()))
                    .collect(Collectors.toList());
        } finally { lock.readLock().unlock(); }
    }

    public List<Booking> findBookingsByProperty(String propertyId) {
        lock.readLock().lock();
        try { return bookings.values().stream().filter(b -> b.getPropertyId().equals(propertyId)).collect(Collectors.toList()); }
        finally { lock.readLock().unlock(); }
    }

    public List<Booking> findBookingsByGuest(String guestId) {
        lock.readLock().lock();
        try { return bookings.values().stream().filter(b -> b.getGuestId().equals(guestId)).collect(Collectors.toList()); }
        finally { lock.readLock().unlock(); }
    }

    public List<Review> findReviewsForProperty(String propertyId) {
        lock.readLock().lock();
        try { return reviews.values().stream().filter(r -> r.getPropertyId().equals(propertyId)).collect(Collectors.toList()); }
        finally { lock.readLock().unlock(); }
    }

    public List<Message> conversation(String userA, String userB) {
        lock.readLock().lock();
        try {
            return messages.values().stream()
                    .filter(m -> (m.getFromUserId().equals(userA) && m.getToUserId().equals(userB))
                            || (m.getFromUserId().equals(userB) && m.getToUserId().equals(userA)))
                    .sorted((m1, m2) -> m1.getSentAt().compareTo(m2.getSentAt()))
                    .collect(Collectors.toList());
        } finally { lock.readLock().unlock(); }
    }
}
