package com.airlite.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Property {
    private String id;
    private String ownerId;
    private String title;
    private String description;
    private String location;
    private double pricePerNight;
    private List<String> amenities = new ArrayList<>();

    public Property() {}

    public static Property create(String ownerId, String title, String description, String location, double pricePerNight, List<String> amenities) {
        Property p = new Property();
        p.id = UUID.randomUUID().toString();
        p.ownerId = ownerId;
        p.title = title;
        p.description = description;
        p.location = location;
        p.pricePerNight = pricePerNight;
        if (amenities != null) p.amenities = new ArrayList<>(amenities);
        return p;
    }

    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public double getPricePerNight() { return pricePerNight; }
    public List<String> getAmenities() { return amenities; }

    public void setId(String id) { this.id = id; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setLocation(String location) { this.location = location; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }
    public void setAmenities(List<String> amenities) { this.amenities = amenities; }
}
