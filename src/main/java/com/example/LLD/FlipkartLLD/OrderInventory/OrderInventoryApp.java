package com.example.LLD.FlipkartLLD.OrderInventory;

import com.example.LLD.FlipkartLLD.OrderInventory.repository.*;
import com.example.LLD.FlipkartLLD.OrderInventory.service.OrderInventoryService;

import java.util.List;

public class OrderInventoryApp {
    public static void main(String[] args) {
        // Wire layers
        SellerRepository sellerRepo = new SellerRepository();
        OrderRepository orderRepo = new OrderRepository();
        OrderInventoryService service = new OrderInventoryService(sellerRepo, orderRepo);

        // init
        service.init(10);

        // Create sellers
        service.createSeller("seller-0",
                List.of("110001", "560092", "452001", "700001"),
                List.of("netbanking", "cash", "upi"));

        service.createSeller("seller-1",
                List.of("400050", "110001", "600032", "560092"),
                List.of("netbanking", "cash", "upi"));

        // Add inventory
        System.out.println(service.addInventory(0, "seller-1", 52));  // inventory added
        System.out.println(service.addInventory(0, "seller-0", 32));  // inventory added

        // Create orders
        System.out.println(service.createOrder("order-1", "400050", "seller-1", 0, 5, "upi"));  // order placed
        System.out.println("inventory: " + service.getInventory(0, "seller-1"));                  // 47

        System.out.println(service.createOrder("order-2", "560092", "seller-0", 0, 1, "upi"));   // order placed
        System.out.println("inventory: " + service.getInventory(0, "seller-0"));                  // 31

        // === Edge cases ===
        System.out.println("\n=== Edge Cases ===");
        // Pincode not serviceable
        System.out.println(service.createOrder("order-3", "999999", "seller-0", 0, 1, "upi"));
        // pincode unserviceable

        // Payment not supported
        System.out.println(service.createOrder("order-4", "110001", "seller-0", 0, 1, "credit card"));
        // payment mode not supported

        // Insufficient inventory
        System.out.println(service.createOrder("order-5", "110001", "seller-0", 0, 999, "upi"));
        // insufficient product inventory

        // === Multi-threaded test ===
        System.out.println("\n=== Multi-Thread Test ===");
        service.addInventory(1, "seller-0", 10);

        Thread t1 = new Thread(() ->
                System.out.println("T1: " + service.createOrder("mt-1", "110001", "seller-0", 1, 6, "upi")));
        Thread t2 = new Thread(() ->
                System.out.println("T2: " + service.createOrder("mt-2", "110001", "seller-0", 1, 6, "upi")));

        t1.start();
        t2.start();
        try { t1.join(); t2.join(); } catch (InterruptedException ignored) {}

        // Only one should succeed (10 items, each wants 6)
        System.out.println("remaining: " + service.getInventory(1, "seller-0"));
        // Either 4 (one succeeded) — the other got "insufficient product inventory"
    }
}

