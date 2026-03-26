package com.example.LLD.FlipkartLLD.GymFitness.entity;

import java.util.HashSet;
import java.util.Set;

public class User {
    private final String userId;
    private final String name;
    private final Set<String> bookedTimeRanges; // "start|end" — for conflict detection in bonus

    public User(String userId, String name) {
        this.userId = userId;
        this.name = name;
        this.bookedTimeRanges = new HashSet<>();
    }

    public String getUserId() { return userId; }
    public String getName()   { return name; }

    public boolean hasBookingAt(int start, int end) {
        return bookedTimeRanges.contains(start + "|" + end);
    }

    public void addBooking(int start, int end)    { bookedTimeRanges.add(start + "|" + end); }
    public void removeBooking(int start, int end) { bookedTimeRanges.remove(start + "|" + end); }
}

