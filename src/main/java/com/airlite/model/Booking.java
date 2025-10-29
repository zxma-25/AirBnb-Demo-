package com.airlite.model;

import java.time.LocalDate;
import java.util.UUID;

public class Booking {
    private String id;
    private String propertyId;
    private String guestId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BookingStatus status;

    public Booking() {}

    public static Booking create(String propertyId, String guestId, LocalDate checkIn, LocalDate checkOut) {
        Booking b = new Booking();
        b.id = UUID.randomUUID().toString();
        b.propertyId = propertyId;
        b.guestId = guestId;
        b.checkIn = checkIn;
        b.checkOut = checkOut;
        b.status = BookingStatus.PENDING;
        return b;
    }

    public String getId() { return id; }
    public String getPropertyId() { return propertyId; }
    public String getGuestId() { return guestId; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public BookingStatus getStatus() { return status; }

    public void setId(String id) { this.id = id; }
    public void setPropertyId(String propertyId) { this.propertyId = propertyId; }
    public void setGuestId(String guestId) { this.guestId = guestId; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public void setStatus(BookingStatus status) { this.status = status; }
}
