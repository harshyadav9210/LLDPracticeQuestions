package com.example.LLD.FlipkartLLD.LoyaltyProgram;

import com.example.LLD.FlipkartLLD.LoyaltyProgram.repository.UserRepository;
import com.example.LLD.FlipkartLLD.LoyaltyProgram.service.*;

public class LoyaltyApp {
    public static void main(String[] args) {
        UserRepository userRepo = new UserRepository();
        DiscountStrategy discountStrategy = new HistoryBasedDiscount();
        LoyaltyService service = new LoyaltyService(userRepo, discountStrategy);

        // === Example 1: Onboard + Bronze Purchase ===
        System.out.println("=== Example 1 ===");
        System.out.println(service.onboard("user1"));
        // ONBOARDED,user1
        System.out.println(service.purchase("user1", 800.00, 0.00, false));
        // PURCHASE_SUCCESS,0.0,0.0,80.0,800.0,80.0,Bronze,1

        // === Example 2: Not Enough Points ===
        System.out.println("\n=== Example 2 ===");
        System.out.println(service.purchase("user1", 4200.00, 100.00, false));
        // NOT_ENOUGH_POINTS

        // === Example 3: Reach Silver + Redeem as Silver ===
        System.out.println("\n=== Example 3 ===");
        System.out.println(service.purchase("user1", 4200.00, 0.00, false));
        // PURCHASE_SUCCESS,0.0,0.0,420.0,4200.0,500.0,Silver,2

        System.out.println(service.purchase("user1", 3000.00, 300.00, false));
        // PURCHASE_SUCCESS,300.0,0.0,337.5,2700.0,537.5,Silver,3

        // === Example 4: Reach Gold + Bonus Discount ===
        System.out.println("\n=== Example 4 ===");
        System.out.println(service.purchase("user1", 5000.00, 0.00, false));
        // PURCHASE_SUCCESS,0.0,0.0,625.0,5000.0,1162.5,Gold,4

        System.out.println(service.purchase("user1", 12000.00, 800.00, true));
        // PURCHASE_SUCCESS,800.0,1344.0,1478.4,9856.0,1840.9,Gold,5

        // === Example 5: Get User Stats ===
        System.out.println("\n=== Example 5 ===");
        service.getUserStats("user1").forEach(System.out::println);
        // USER,user1
        // POINTS,1840.9
        // LEVEL,Gold
        // ORDERS,5
        // TOTAL_SPENT,22556.0

        // === Edge Cases ===
        System.out.println("\n=== Edge Cases ===");
        System.out.println(service.onboard("user1"));                                      // USER_ALREADY_EXISTS,user1
        System.out.println(service.purchase("ghost", 100.00, 0.00, false));                // USER_NOT_FOUND
        System.out.println(service.purchase("user1", 0, 0.00, false));                     // INVALID_ORDER_AMOUNT
        System.out.println(service.purchase("user1", 1000.00, -5.00, false));              // INVALID_REDEEM_POINTS
        System.out.println(service.purchase("user1", 1000.00, 5000.00, false));            // NOT_ENOUGH_POINTS
        System.out.println(service.purchase("user1", 1000.00, 1001.00, false));            // NOT_ENOUGH_POINTS (> current)
        service.getUserStats("ghost").forEach(System.out::println);                         // USER_NOT_FOUND,ghost
    }
}

