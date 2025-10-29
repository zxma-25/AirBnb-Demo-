package com.airlite.service;

import com.airlite.model.Review;
import com.airlite.persistence.DataStore;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ReviewService {
    private final DataStore dataStore;

    public ReviewService(DataStore dataStore) { this.dataStore = dataStore; }

    public Review addReview(String propertyId, String reviewerId, int rating, String comment) {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating 1-5");
        Objects.requireNonNull(propertyId);
        Objects.requireNonNull(reviewerId);
        Review r = Review.create(propertyId, reviewerId, rating, comment == null ? "" : comment.trim());
        dataStore.upsertReview(r);
        return r;
    }

    public double averageRating(String propertyId) {
        List<Review> reviews = dataStore.findReviewsForProperty(propertyId);
        return reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
    }

    public List<Review> listForProperty(String propertyId) {
        return dataStore.findReviewsForProperty(propertyId).stream()
                .sorted((a,b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .collect(Collectors.toList());
    }
}
