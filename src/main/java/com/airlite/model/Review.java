package com.airlite.model;

import java.time.Instant;
import java.util.UUID;

public class Review {
    private String id;
    private String propertyId;
    private String reviewerId;
    private int rating; // 1-5
    private String comment;
    private Instant createdAt;

    public Review() {}

    public static Review create(String propertyId, String reviewerId, int rating, String comment) {
        Review r = new Review();
        r.id = UUID.randomUUID().toString();
        r.propertyId = propertyId;
        r.reviewerId = reviewerId;
        r.rating = rating;
        r.comment = comment;
        r.createdAt = Instant.now();
        return r;
    }

    public String getId() { return id; }
    public String getPropertyId() { return propertyId; }
    public String getReviewerId() { return reviewerId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public Instant getCreatedAt() { return createdAt; }

    public void setId(String id) { this.id = id; }
    public void setPropertyId(String propertyId) { this.propertyId = propertyId; }
    public void setReviewerId(String reviewerId) { this.reviewerId = reviewerId; }
    public void setRating(int rating) { this.rating = rating; }
    public void setComment(String comment) { this.comment = comment; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
