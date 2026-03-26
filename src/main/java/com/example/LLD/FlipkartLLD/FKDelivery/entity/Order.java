package com.example.LLD.FlipkartLLD.FKDelivery.entity;

public class Order {
    private final String orderName;
    private final String pincode;
    private final String orderingTime;      // creationTime or scheduledStartTime
    private final boolean scheduled;
    private final int durationMinutes;      // 0 for non-scheduled (instant)
    private boolean delivered;

    // Non-scheduled order
    public Order(String orderName, String pincode, String creationTime) {
        this.orderName = orderName;
        this.pincode = pincode;
        this.orderingTime = creationTime;
        this.scheduled = false;
        this.durationMinutes = 0;
        this.delivered = false;
    }

    // Scheduled order
    public Order(String orderName, String pincode, String scheduledStartTime, int durationMinutes) {
        this.orderName = orderName;
        this.pincode = pincode;
        this.orderingTime = scheduledStartTime;
        this.scheduled = true;
        this.durationMinutes = durationMinutes;
        this.delivered = false;
    }

    public String getOrderName()     { return orderName; }
    public String getPincode()       { return pincode; }
    public String getOrderingTime()  { return orderingTime; }
    public boolean isScheduled()     { return scheduled; }
    public int getDurationMinutes()  { return durationMinutes; }
    public boolean isDelivered()     { return delivered; }

    public void markDelivered()      { this.delivered = true; }
}

