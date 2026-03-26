package com.example.LLD.FlipkartLLD.OrderInventory.entity;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Seller {
    private final String sellerId;
    private final Set<String> serviceablePincodes;
    private final Set<String> paymentModes;
    private final ConcurrentHashMap<Integer, AtomicInteger> inventory;  // productId → count

    public Seller(String sellerId, List<String> serviceablePincodes, List<String> paymentModes) {
        this.sellerId = sellerId;
        this.serviceablePincodes = ConcurrentHashMap.newKeySet();
        this.serviceablePincodes.addAll(serviceablePincodes);
        this.paymentModes = ConcurrentHashMap.newKeySet();
        this.paymentModes.addAll(paymentModes);
        this.inventory = new ConcurrentHashMap<>();
    }

    public String getSellerId()                { return sellerId; }
    public boolean canServicePincode(String p) { return serviceablePincodes.contains(p); }
    public boolean supportsPayment(String m)   { return paymentModes.contains(m); }

    public void addInventory(int productId, int delta) {
        inventory.computeIfAbsent(productId, k -> new AtomicInteger(0)).addAndGet(delta);
    }

    public int getInventory(int productId) {
        AtomicInteger count = inventory.get(productId);
        return count != null ? count.get() : 0;
    }

    /**
     * Atomically try to deduct productCount from inventory.
     * Returns true if successful, false if insufficient.
     */
    public boolean tryDeductInventory(int productId, int productCount) {
        AtomicInteger count = inventory.get(productId);
        if (count == null) return false;

        // CAS loop for atomic deduction
        while (true) {
            int current = count.get();
            if (current < productCount) return false;
            if (count.compareAndSet(current, current - productCount)) return true;
        }
    }
}

