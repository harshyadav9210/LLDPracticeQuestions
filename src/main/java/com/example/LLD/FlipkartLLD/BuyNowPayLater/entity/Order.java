package com.example.LLD.FlipkartLLD.BuyNowPayLater.entity;

import java.util.Map;
import java.util.TreeMap;

public class Order {
    private final String orderId;
    private final String userId;
    private final TreeMap<String, Integer> items;    // sorted by item name for display
    private final int purchaseDay;
    private final long totalAmount;
    private long pendingAmount;

    public Order(String orderId, String userId, TreeMap<String, Integer> items, int purchaseDay, long totalAmount) {
        this.orderId = orderId;
        this.userId = userId;
        this.items = items;
        this.purchaseDay = purchaseDay;
        this.totalAmount = totalAmount;
        this.pendingAmount = totalAmount;
    }

    public String getOrderId()      { return orderId; }
    public String getUserId()       { return userId; }
    public int getPurchaseDay()     { return purchaseDay; }
    public long getTotalAmount()    { return totalAmount; }
    public long getPendingAmount()  { return pendingAmount; }
    public int getDueDay()          { return purchaseDay + 30; }
    public boolean isCleared()      { return pendingAmount == 0; }

    public void clearDue() { this.pendingAmount = 0; }

    public String getItemsDisplay() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            if (!first) sb.append("|");
            sb.append(entry.getKey()).append(":").append(entry.getValue());
            first = false;
        }
        return sb.toString();
    }
}

