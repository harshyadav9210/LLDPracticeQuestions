package com.example.LLD.FlipkartLLD.BuyNowPayLater;

import com.example.LLD.FlipkartLLD.BuyNowPayLater.repository.*;
import com.example.LLD.FlipkartLLD.BuyNowPayLater.service.*;

import java.util.List;

public class BNPLApp {
    public static void main(String[] args) {
        // Wire up layers: repositories → services → orchestrator
        InventoryRepository inventoryRepo = new InventoryRepository();
        UserRepository userRepo = new UserRepository();
        OrderRepository orderRepo = new OrderRepository();

        InventoryService inventoryService = new InventoryService(inventoryRepo);
        UserService userService = new UserService(userRepo);
        BNPLService bnplService = new BNPLService(inventoryService, userService, orderRepo);

        // === Example 1: Seed, register, buy, view summary ===
        System.out.println("=== Example 1 ===");
        inventoryService.seedInventory(List.of("Shoes,5,200", "Watch,10,1000", "T-Shirt,14,2000"));
        userService.registerUser("Akshay", 5000);

        System.out.println("buy OD_1: " + bnplService.buy("OD_1", "Akshay", List.of("Shoes,2", "Watch,1"), 19000));  // true

        System.out.println("\nviewInventory:");
        inventoryService.viewInventory().forEach(System.out::println);
        // Shoes,3,200  T-Shirt,14,2000  Watch,9,1000

        System.out.println("\naccountSummary (day 19010):");
        bnplService.accountSummary("Akshay", 19010).forEach(System.out::println);
        // CREDIT_AVAILABLE,3600
        // ORDER,OD_1,19000,1400,Shoes:2|Watch:1
        // DUE,OD_1,19000,19030,1400,PENDING,Shoes:2|Watch:1

        // === Example 2: Insufficient credit ===
        System.out.println("\n=== Example 2 ===");
        inventoryService.seedInventory(List.of("Phone,1,6000"));
        userService.registerUser("Riya", 5000);

        System.out.println("buy Phone: " + bnplService.buy("OD_R1", "Riya", List.of("Phone,1"), 19005));  // false (6000 > 5000)

        System.out.println("\nviewInventory:");
        inventoryService.viewInventory().forEach(System.out::println);
        // Phone,1,6000 (unchanged)

        System.out.println("\naccountSummary Riya:");
        bnplService.accountSummary("Riya", 19005).forEach(System.out::println);
        // CREDIT_AVAILABLE,5000

        // === Example 3: Blacklist + clear dues ===
        System.out.println("\n=== Example 3 ===");
        inventoryService.seedInventory(List.of("Book,10,100"));
        userService.registerUser("Neha", 1000);

        System.out.println("buy OD_N1: " + bnplService.buy("OD_N1", "Neha", List.of("Book,1"), 100));   // true
        System.out.println("buy OD_N2: " + bnplService.buy("OD_N2", "Neha", List.of("Book,1"), 101));   // true
        System.out.println("buy OD_N3: " + bnplService.buy("OD_N3", "Neha", List.of("Book,1"), 102));   // true

        System.out.println("\naccountSummary (day 140):");
        bnplService.accountSummary("Neha", 140).forEach(System.out::println);
        // All 3 orders DELAYED

        System.out.println("\nisBlacklisted (day 140): " + bnplService.isBlacklisted("Neha", 140));  // true

        System.out.println("buy while blacklisted: " + bnplService.buy("OD_N4", "Neha", List.of("Book,1"), 140));  // false

        bnplService.clearDues("Neha", List.of("OD_N1", "OD_N2", "OD_N3"), 140);

        System.out.println("\nisBlacklisted after clear: " + bnplService.isBlacklisted("Neha", 140));  // false

        System.out.println("\naccountSummary after clear:");
        bnplService.accountSummary("Neha", 140).forEach(System.out::println);
        // CREDIT_AVAILABLE,1000  (all restored, no DUE lines)
    }
}
