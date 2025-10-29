package com.airlite.service;

import com.airlite.model.Property;
import com.airlite.persistence.DataStore;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ListingService {
    private final DataStore dataStore;

    public ListingService(DataStore dataStore) { this.dataStore = dataStore; }

    public Property createProperty(String ownerId, String title, String description, String location, double pricePerNight, List<String> amenities) {
        Objects.requireNonNull(ownerId);
        Objects.requireNonNull(title);
        if (pricePerNight < 0) throw new IllegalArgumentException("Price must be non-negative");
        Property p = Property.create(ownerId, title.trim(), description == null ? "" : description.trim(), location == null ? "" : location.trim(), pricePerNight, amenities);
        dataStore.upsertProperty(p);
        return p;
    }

    public List<Property> search(String text) {
        return dataStore.searchProperties(text);
    }

    public List<Property> listByOwner(String ownerId) {
        return dataStore.listProperties().stream()
                .filter(p -> p.getOwnerId().equals(ownerId))
                .sorted((a,b) -> a.getTitle().compareToIgnoreCase(b.getTitle()))
                .collect(Collectors.toList());
    }
}
