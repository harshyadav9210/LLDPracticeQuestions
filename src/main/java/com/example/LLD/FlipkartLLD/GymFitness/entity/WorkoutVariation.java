package com.example.LLD.FlipkartLLD.GymFitness.entity;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a single bookable workout type within a time slot at a center.
 * e.g. "Weights" from 6am-7am at Koramangala with 50 seats.
 */
public class WorkoutVariation {
    private final String workoutType;
    private final int startHour;
    private final int totalSeats;
    private int availableSeats;
    private final Set<String> bookedUsers;

    public WorkoutVariation(String workoutType, int startHour, int totalSeats) {
        this.workoutType = workoutType;
        this.startHour = startHour;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.bookedUsers = new HashSet<>();
    }

    public String getWorkoutType()         { return workoutType; }
    public int getStartHour()              { return startHour; }
    public int getEndHour()                { return startHour + 1; }
    public int getAvailableSeats()         { return availableSeats; }
    public Set<String> getBookedUsers()    { return bookedUsers; }

    public void book(String userId) {
        bookedUsers.add(userId);
        availableSeats--;
    }

    public void cancel(String userId) {
        bookedUsers.remove(userId);
        availableSeats++;
    }
}
