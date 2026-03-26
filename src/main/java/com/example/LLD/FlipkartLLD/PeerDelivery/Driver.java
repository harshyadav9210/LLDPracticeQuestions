package com.example.LLD.FlipkartLLD.PeerDelivery;

class Driver {
    private final String id;
    private String currentOrderId;

    Driver(String id) {
        this.id = id;
        this.currentOrderId = null;
    }

    String getId()          { return id; }
    boolean isAvailable()   { return currentOrderId == null; }

    void assignOrder(String orderId) { this.currentOrderId = orderId; }
    void freeUp()                    { this.currentOrderId = null; }

    String getStatus() {
        return isAvailable() ? "AVAILABLE" : "BUSY:" + currentOrderId;
    }
}

