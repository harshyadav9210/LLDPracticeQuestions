package com.example.LLD.FlipkartLLD.DoctorAppointment.repository;

import com.example.LLD.FlipkartLLD.DoctorAppointment.entity.Booking;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

public class BookingRepository {
    private final Map<String, Booking> bookings = new HashMap<>();           // bookingId → Booking
    private final Map<String, String> slotBookings = new HashMap<>();        // "doctorName|startTime" → bookingId (confirmed)
    private final Map<String, Queue<String>> waitlists = new HashMap<>();    // "doctorName|startTime" → FIFO queue of bookingIds

    // --- Booking CRUD ---
    public void addBooking(Booking booking)          { bookings.put(booking.getBookingId(), booking); }
    public Booking getBooking(String bookingId)      { return bookings.get(bookingId); }
    public Iterable<Booking> getAllBookings()         { return bookings.values(); }

    // --- Slot occupancy ---
    public boolean isSlotBooked(String slotKey)      { return slotBookings.containsKey(slotKey); }
    public void bookSlot(String slotKey, String id)  { slotBookings.put(slotKey, id); }
    public void freeSlot(String slotKey)             { slotBookings.remove(slotKey); }

    // --- Waitlist ---
    public Queue<String> getWaitlist(String slotKey) { return waitlists.get(slotKey); }
    public void addToWaitlist(String slotKey, String bookingId) {
        waitlists.computeIfAbsent(slotKey, k -> new java.util.LinkedList<>()).offer(bookingId);
    }
    public void removeFromWaitlist(String slotKey, String bookingId) {
        Queue<String> q = waitlists.get(slotKey);
        if (q != null) q.remove(bookingId);
    }
}

