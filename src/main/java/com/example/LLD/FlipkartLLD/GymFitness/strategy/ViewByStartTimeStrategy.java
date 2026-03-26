package com.example.LLD.FlipkartLLD.GymFitness.strategy;

import com.example.LLD.FlipkartLLD.GymFitness.entity.Center;
import com.example.LLD.FlipkartLLD.GymFitness.entity.WorkoutVariation;

import java.util.*;

/** Sorts results by slot start time (ascending), tie-break by centerName. */
public class ViewByStartTimeStrategy implements ViewStrategy {

    @Override
    public List<String> view(Collection<Center> centers, String workoutType, String centerName) {
        boolean allCenters = (centerName == null || centerName.isEmpty() || centerName.equals("*"));

        List<WorkoutVariation> filtered = new ArrayList<>();
        for (Center center : centers) {
            if (!allCenters && !center.getName().equals(centerName)) continue;
            for (WorkoutVariation v : center.getAllSlots()) {
                if (v.getWorkoutType().equals(workoutType)) filtered.add(v);
            }
        }

        filtered.sort(Comparator.comparingInt(WorkoutVariation::getStartHour));

        List<String> result = new ArrayList<>();
        for (WorkoutVariation v : filtered) {
            result.add(v.getWorkoutType() + "|" + v.getStartHour() + "-" + v.getEndHour()
                    + "|seats=" + v.getAvailableSeats());
        }
        return result;
    }
}
