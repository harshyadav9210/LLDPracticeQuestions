package com.example.LLD.FlipkartLLD.GymFitness.entity;

import java.util.*;

public class Center {
    private final String name;
    private final List<TimeRange> timings;
    private final Set<String> allowedWorkouts;
    private final Map<String, WorkoutVariation> workoutSlots; // "workoutType|startHour" → WorkoutVariation

    public Center(String name, List<TimeRange> timings, Set<String> allowedWorkouts) {
        this.name = name;
        this.timings = timings;
        this.allowedWorkouts = allowedWorkouts;
        this.workoutSlots = new LinkedHashMap<>();
    }

    // --- Getters ---
    public String getName()                    { return name; }
    public Set<String> getAllowedWorkouts()     { return allowedWorkouts; }
    public Collection<WorkoutVariation> getAllSlots() { return workoutSlots.values(); }

    // --- Timing validation ---
    public boolean isWithinTimings(int startHour) {
        for (TimeRange range : timings) {
            if (range.contains(startHour)) return true;
        }
        return false;
    }

    // --- Workout slot operations ---
    private String slotKey(String workoutType, int startHour) {
        return workoutType + "|" + startHour;
    }

    public boolean hasSlot(String workoutType, int startHour) {
        return workoutSlots.containsKey(slotKey(workoutType, startHour));
    }

    public void addSlot(String workoutType, int startHour, WorkoutVariation variation) {
        workoutSlots.put(slotKey(workoutType, startHour), variation);
    }

    public WorkoutVariation findVariation(String workoutType, int startHour) {
        return workoutSlots.get(slotKey(workoutType, startHour));
    }
}
