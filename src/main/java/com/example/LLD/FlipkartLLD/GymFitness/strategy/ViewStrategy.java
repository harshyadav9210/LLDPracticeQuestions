package com.example.LLD.FlipkartLLD.GymFitness.strategy;

import com.example.LLD.FlipkartLLD.GymFitness.entity.Center;

import java.util.Collection;
import java.util.List;

/**
 * Strategy interface for viewing workout availability.
 * Implement this to add new view patterns without changing GymService.
 */
public interface ViewStrategy {
    /**
     * @param centers    all centers in the system
     * @param workoutType filter by workout type
     * @param centerName  filter by center name; "*" or empty means all centers
     * @return formatted display strings: "centerName|workoutType|start|end|availableSeats"
     */
    List<String> view(Collection<Center> centers, String workoutType, String centerName);
}

