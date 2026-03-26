package com.example.LLD.FlipkartLLD.GymFitness;

import com.example.LLD.FlipkartLLD.GymFitness.repository.CenterRepository;
import com.example.LLD.FlipkartLLD.GymFitness.repository.UserRepository;
import com.example.LLD.FlipkartLLD.GymFitness.service.GymService;
import com.example.LLD.FlipkartLLD.GymFitness.service.UserService;
import com.example.LLD.FlipkartLLD.GymFitness.strategy.ViewByStartTimeStrategy;
import com.example.LLD.FlipkartLLD.GymFitness.strategy.ViewStrategy;

import java.util.List;

public class GymFitnessApp {
    public static void main(String[] args) {

        CenterRepository centerRepo = new CenterRepository();
        UserRepository userRepo = new UserRepository();
        UserService userService = new UserService(userRepo);
        GymService service = new GymService(centerRepo, userService);
        ViewStrategy viewByStartTime = new ViewByStartTimeStrategy();

        // 1. Onboard Centers
        service.onboardCenter("koramangala", List.of("6AM-9AM", "6PM-9PM"),
                List.of("weights", "cardio", "yoga", "swimming"));
        service.onboardCenter("bellandur", List.of("6AM-9AM", "6PM-9PM"),
                List.of("weights", "cardio", "yoga"));

        // 2. Add Workouts (multiple workouts at same hour is fine)
        System.out.println(service.addWorkoutSlot("koramangala", "weights", 6, 50));   // true
        System.out.println(service.addWorkoutSlot("koramangala", "cardio", 6, 40));    // true — same hour
        System.out.println(service.addWorkoutSlot("koramangala", "yoga", 7, 30));      // true
        System.out.println(service.addWorkoutSlot("koramangala", "swimming", 8, 20));  // true
        System.out.println(service.addWorkoutSlot("koramangala", "weights", 18, 60));  // true
        System.out.println(service.addWorkoutSlot("bellandur", "weights", 6, 30));     // true
        System.out.println(service.addWorkoutSlot("bellandur", "swimming", 8, 10));    // false — not allowed
        System.out.println(service.addWorkoutSlot("bellandur", "weights", 10, 30));    // false — outside timings
        System.out.println(service.addWorkoutSlot("koramangala", "weights", 6, 100));  // false — duplicate

        // 3. Register Users
        System.out.println(service.registerUser("vaibhav", "Vaibhav"));
        System.out.println(service.registerUser("arjun", "Arjun"));
        System.out.println(service.registerUser("vaibhav", "Vaibhav")); // USER_ALREADY_EXISTS

        // 4. View Availability
        System.out.println("\n--- View weights all centers ---");
        service.viewWorkouts("weights", "*", viewByStartTime).forEach(System.out::println);

        // 5. Book
        System.out.println("\n--- Book ---");
        System.out.println(service.bookSession("vaibhav", "koramangala", "weights", 6));  // BOOKED
        System.out.println(service.bookSession("arjun", "koramangala", "weights", 6));    // BOOKED
        System.out.println(service.bookSession("vaibhav", "koramangala", "weights", 6));  // ALREADY_BOOKED
        System.out.println(service.bookSession("unknown", "koramangala", "weights", 6));  // USER_NOT_FOUND

        // 6. Cancel
        System.out.println("\n--- Cancel ---");
        System.out.println(service.cancelSession("arjun", "koramangala", "weights", 6));  // CANCELLED
        System.out.println(service.cancelSession("arjun", "koramangala", "weights", 6));  // BOOKING_NOT_FOUND

        // 7. Bonus: Nearest Slot
        System.out.println("\n--- Nearest Slot ---");
        System.out.println(service.findNearestSlot("vaibhav", "koramangala", "weights"));  // 18-19 (6 booked)
        System.out.println(service.findNearestSlot("vaibhav", "koramangala", "yoga"));     // 7-8
    }
}
