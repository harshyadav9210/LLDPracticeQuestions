package com.example.LLD.FlipkartLLD.GymFitness.entity;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a 1-hour block at a center (e.g. 6am-7am).
 * A single time slot can hold multiple WorkoutVariations (Weights, Cardio, Yoga etc.)
 * making it easy to add new workout types without changing structure.
 */
public class TimeSlot {
    private final int startTime;
    private final int endTime;
    private final Map<String, WorkoutVariation> variations; // workoutType → WorkoutVariation

    public TimeSlot(int startTime, int endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.variations = new LinkedHashMap<>();
    }

    public int getStartTime()                          { return startTime; }
    public int getEndTime()                            { return endTime; }
    public Collection<WorkoutVariation> getAllVariations() { return variations.values(); }

    public boolean hasVariation(String workoutType)    { return variations.containsKey(workoutType); }

    public void addVariation(WorkoutVariation variation) {
        variations.put(variation.getWorkoutType(), variation);
    }

    public WorkoutVariation getVariation(String workoutType) {
        return variations.get(workoutType);
    }
}

