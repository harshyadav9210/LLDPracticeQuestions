package com.example.LLD.FlipkartLLD.FKDelivery;

import com.example.LLD.FlipkartLLD.FKDelivery.repository.*;
import com.example.LLD.FlipkartLLD.FKDelivery.service.DeliveryService;

import java.util.List;

public class FKDeliveryApp {
    public static void main(String[] args) {
        // === Example 1: Basic non-scheduled orders ===
        System.out.println("=== Example 1 ===");
        DeliveryService s1 = createService();
        System.out.println(s1.createOrder("Order A", "560087", "2025-03-22, 10:00"));
        System.out.println(s1.createOrder("Order B", "560088", "2025-03-22, 10:01"));
        System.out.println(s1.createOrder("Order C", "560089", "2025-03-22, 10:02"));
        System.out.println(s1.createOrder("Order D", "560087", "2025-03-22, 10:03"));
        System.out.println(s1.createAgent("AgentA", "560087"));
        System.out.println(s1.createAgent("AgentB", "560088"));
        System.out.println(s1.createAgent("AgentC", "560089"));
        System.out.println("\nexecute:");
        s1.execute().forEach(System.out::println);
        // AgentA picks Order A, delivers instantly
        // AgentB picks Order B, delivers instantly
        // AgentC picks Order C, delivers instantly
        // AgentA picks Order D, delivers instantly

        // === Example 2: Tie-breaking by orderName ===
        System.out.println("\n=== Example 2 ===");
        DeliveryService s2 = createService();
        s2.createOrder("Order B", "560087", "2025-03-22, 09:00");
        s2.createOrder("Order A", "560087", "2025-03-22, 09:00");
        s2.createAgent("AgentA", "560087");
        System.out.println("execute:");
        s2.execute().forEach(System.out::println);
        // Order A first (lex smaller), then Order B, both instant at same time

        // === Example 3: Scheduled delivery with delayed pickup ===
        System.out.println("\n=== Example 3 ===");
        DeliveryService s3 = createService();
        s3.createAgent("AgentA", "560087");
        s3.createOrderScheduled("Order A", "560087", "2025-03-22, 10:30", 20);
        s3.createOrderScheduled("Order B", "560087", "2025-03-22, 10:30", 30);
        System.out.println("execute:");
        s3.execute().forEach(System.out::println);
        // Order A: pickup 10:30, complete 10:50
        // Order B: pickup 10:50 (delayed, agent busy), complete 11:20

        // === Example 4: Mixed non-scheduled and scheduled ===
        System.out.println("\n=== Example 4 ===");
        DeliveryService s4 = createService();
        s4.createAgent("AgentA", "560087");
        s4.createOrder("Order X", "560087", "2025-03-22, 10:15");
        s4.createOrderScheduled("Order A", "560087", "2025-03-22, 10:30", 30);
        System.out.println("execute:");
        s4.execute().forEach(System.out::println);
        // Order X: instant at 10:15
        // Order A: pickup 10:30, complete 11:00

        // === Edge cases ===
        System.out.println("\n=== Edge Cases ===");
        DeliveryService s5 = createService();
        System.out.println(s5.createOrder("O1", "111", "2025-01-01, 00:00"));
        System.out.println(s5.createOrder("O1", "111", "2025-01-01, 00:00"));       // ORDER_ALREADY_EXISTS
        System.out.println(s5.createAgent("A1", "111"));
        System.out.println(s5.createAgent("A1", "222"));                              // AGENT_ALREADY_EXISTS
        System.out.println(s5.addAgentPincode("A1", "222"));                          // PINCODE_ADDED
        System.out.println(s5.addAgentPincode("A1", "222"));                          // PINCODE_ALREADY_PRESENT
        System.out.println(s5.addAgentPincode("ghost", "111"));                       // AGENT_NOT_FOUND
        System.out.println(s5.createOrderScheduled("S1", "111", "2025-01-01, 00:00", 0)); // INVALID_SCHEDULE
    }

    private static DeliveryService createService() {
        return new DeliveryService(new OrderRepository(), new AgentRepository());
    }
}

