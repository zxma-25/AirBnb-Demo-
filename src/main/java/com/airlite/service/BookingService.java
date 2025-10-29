package com.airlite.service;

import com.airlite.model.Booking;
import com.airlite.model.BookingStatus;
import com.airlite.persistence.DataStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class BookingService {
    private final DataStore dataStore;

    public BookingService(DataStore dataStore) { this.dataStore = dataStore; }

    public Booking requestBooking(String propertyId, String guestId, LocalDate checkIn, LocalDate checkOut) {
        Objects.requireNonNull(propertyId);
        Objects.requireNonNull(guestId);
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Invalid dates");
        }
        boolean conflict = dataStore.findBookingsByProperty(propertyId).stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .anyMatch(b -> !(checkOut.isBefore(b.getCheckIn()) || checkIn.isAfter(b.getCheckOut())));
        if (conflict) throw new IllegalStateException("Dates conflict with existing booking");
        Booking booking = Booking.create(propertyId, guestId, checkIn, checkOut);
        dataStore.upsertBooking(booking);
        return booking;
    }

    public void updateStatus(String bookingId, BookingStatus status) {
        Booking b = dataStore.listBookings().stream().filter(x -> x.getId().equals(bookingId)).findFirst().orElse(null);
        if (b == null) return;
        b.setStatus(status);
        dataStore.upsertBooking(b);
    }

    public List<Booking> myBookings(String guestId) {
        return dataStore.findBookingsByGuest(guestId).stream()
                .sorted((a,b) -> a.getCheckIn().compareTo(b.getCheckIn()))
                .collect(Collectors.toList());
    }
}
