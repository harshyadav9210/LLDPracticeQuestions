package com.example.LLD.FlipkartLLD.PeerDelivery;

import java.util.*;

public class DeliveryApp {
    public static void main(String[] args) {

        // === Example 1: Basic flow with immediate assignment ===
        System.out.println("=== Example 1 ===");
        PeerToPeerDeliverySystem s1 = new PeerToPeerDeliverySystem(3, 2, List.of("ITEM_1", "ITEM_2"));

        System.out.println(s1.createOrder("O1", "user-0", "ITEM_1"));      // ACCEPTED
        System.out.println(s1.getOrderStatus("O1"));                        // ASSIGNED
        System.out.println(s1.getDriverStatus("dv-0"));                     // BUSY:O1
        System.out.println(s1.getDriverStatus("dv-1"));                     // AVAILABLE
        System.out.println(s1.pickUpOrder("dv-0", "O1"));                   // PICKED_UP
        System.out.println(s1.cancelOrder("O1"));                           // ERROR
        System.out.println(s1.deliverOrder("dv-0", "O1"));                  // DELIVERED
        System.out.println(s1.getDriverStatus("dv-0"));                     // AVAILABLE

        // === Example 2: Cancel before pickup frees driver + invalid input ===
        System.out.println("\n=== Example 2 ===");
        PeerToPeerDeliverySystem s2 = new PeerToPeerDeliverySystem(2, 1, List.of("ITEM_A"));

        System.out.println(s2.createOrder("O1", "user-0", "ITEM_A"));      // ACCEPTED
        System.out.println(s2.getDriverStatus("dv-0"));                     // BUSY:O1
        System.out.println(s2.cancelOrder("O1"));                           // CANCELED
        System.out.println(s2.getDriverStatus("dv-0"));                     // AVAILABLE
        System.out.println(s2.pickUpOrder("dv-0", "O1"));                   // ERROR
        System.out.println(s2.createOrder("BAD1", "user-0", "UNKNOWN"));    // INVALID
        System.out.println(s2.createOrder("O2", "user-1", "ITEM_A"));      // ACCEPTED
        System.out.println(s2.getOrderStatus("O2"));                        // ASSIGNED
        System.out.println(s2.getDriverStatus("dv-0"));                     // BUSY:O2

        // === Example 3: Pending queue + FIFO assignment + cancel skips ===
        System.out.println("\n=== Example 3 ===");
        PeerToPeerDeliverySystem s3 = new PeerToPeerDeliverySystem(3, 1, List.of("X", "Y"));

        System.out.println(s3.createOrder("O1", "user-0", "X"));           // ACCEPTED
        System.out.println(s3.pickUpOrder("dv-0", "O1"));                   // PICKED_UP
        System.out.println(s3.createOrder("O2", "user-1", "Y"));           // PENDING
        System.out.println(s3.createOrder("O3", "user-2", "X"));           // PENDING
        System.out.println(s3.getOrderStatus("O2"));                        // CREATED
        System.out.println(s3.getOrderStatus("O3"));                        // CREATED
        System.out.println(s3.cancelOrder("O3"));                           // CANCELED
        System.out.println(s3.deliverOrder("dv-0", "O1"));                  // DELIVERED (auto-assigns O2)
        System.out.println(s3.getOrderStatus("O2"));                        // ASSIGNED
        System.out.println(s3.getDriverStatus("dv-0"));                     // BUSY:O2
        System.out.println(s3.pickUpOrder("dv-0", "O3"));                   // ERROR
    }
}

