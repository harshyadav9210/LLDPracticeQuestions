package com.example.LLD.FlipkartLLD.GymFitness.service;

import com.example.LLD.FlipkartLLD.GymFitness.entity.*;
import com.example.LLD.FlipkartLLD.GymFitness.repository.CenterRepository;
import com.example.LLD.FlipkartLLD.GymFitness.strategy.ViewStrategy;

import java.util.*;

public class GymService {
    private final CenterRepository centerRepo;
    private final UserService userService;

    public GymService(CenterRepository centerRepo, UserService userService) {
        this.centerRepo = centerRepo;
        this.userService = userService;
    }

    public void onboardCenter(String centerName, List<String> centerTimings, List<String> workoutTypes) {
        List<TimeRange> timings = new ArrayList<>();
        for (String t : centerTimings) timings.add(new TimeRange(t));
        centerRepo.put(centerName, new Center(centerName, timings, new HashSet<>(workoutTypes)));
    }

    // same time slot can have multiple workouts (Weights + Cardio at 6-7am)
    public boolean addWorkoutSlot(String centerName, String workoutType, int startHour, int totalSeats) {
        Center center = centerRepo.get(centerName);
        if (center == null || totalSeats <= 0) return false;
        if (!center.getAllowedWorkouts().contains(workoutType)) return false;
        if (!center.isWithinTimings(startHour)) return false;
        if (center.hasSlot(workoutType, startHour)) return false; // admin enters only once

        center.addSlot(workoutType, startHour, new WorkoutVariation(workoutType, startHour, totalSeats));
        return true;
    }

    public List<String> viewWorkouts(String workoutType, String centerName, ViewStrategy strategy) {
        return strategy.view(centerRepo.getAll(), workoutType, centerName);
    }

    public String registerUser(String userId, String name) {
        return userService.registerUser(userId, name);
    }

    public String bookSession(String userId, String centerName, String workoutType, int startHour) {
        User user = userService.get(userId);
        if (user == null) return "USER_NOT_FOUND";

        Center center = centerRepo.get(centerName);
        if (center == null) return "SLOT_NOT_FOUND";

        WorkoutVariation variation = center.findVariation(workoutType, startHour);
        if (variation == null) return "SLOT_NOT_FOUND";
        if (variation.getBookedUsers().contains(userId)) return "ALREADY_BOOKED";
        if (variation.getAvailableSeats() <= 0) return "NO_SEATS";

        variation.book(userId);
        user.addBooking(startHour);
        return "BOOKED";
    }

    public String cancelSession(String userId, String centerName, String workoutType, int startHour) {
        User user = userService.get(userId);
        if (user == null) return "USER_NOT_FOUND";

        Center center = centerRepo.get(centerName);
        if (center == null) return "SLOT_NOT_FOUND";

        WorkoutVariation variation = center.findVariation(workoutType, startHour);
        if (variation == null) return "SLOT_NOT_FOUND";
        if (!variation.getBookedUsers().contains(userId)) return "BOOKING_NOT_FOUND";

        variation.cancel(userId);
        user.removeBooking(startHour,);
        return "CANCELLED";
    }

    // Bonus: nearest slot for same workout/center, skipping user's booked hours
    public String findNearestSlot(String userId, String centerName, String workoutType) {
        User user = userService.get(userId);
        if (user == null) return "USER_NOT_FOUND";

        Center center = centerRepo.get(centerName);
        if (center == null) return "CENTER_NOT_FOUND";

        List<WorkoutVariation> candidates = new ArrayList<>();
        for (WorkoutVariation v : center.getAllSlots()) {
            if (!v.getWorkoutType().equals(workoutType)) continue;
            if (v.getAvailableSeats() <= 0) continue;
            if (user.hasBookingAt(v.getStartHour())) continue;
            candidates.add(v);
        }

        if (candidates.isEmpty()) return "NO_SLOT_AVAILABLE";

        candidates.sort(Comparator.comparingInt(WorkoutVariation::getStartHour));
        WorkoutVariation nearest = candidates.get(0);
        return centerName + "|" + workoutType + "|" + nearest.getStartHour()
                + "-" + nearest.getEndHour() + "|seats=" + nearest.getAvailableSeats();
    }
}
