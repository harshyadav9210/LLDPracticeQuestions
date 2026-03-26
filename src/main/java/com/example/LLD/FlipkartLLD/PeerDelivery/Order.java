package com.example.LLD.FlipkartLLD.PeerDelivery;

class Order {
    private final String id;
    private final String customerId;
    private final String itemId;
    private OrderStatus status;
    private String assignedDriverId;

    Order(String id, String customerId, String itemId) {
        this.id = id;
        this.customerId = customerId;
        this.itemId = itemId;
        this.status = OrderStatus.CREATED;
        this.assignedDriverId = null;
    }

    String getId()                  { return id; }
    String getCustomerId()          { return customerId; }
    String getItemId()              { return itemId; }
    OrderStatus getStatus()         { return status; }
    String getAssignedDriverId()    { return assignedDriverId; }

    void assign(String driverId) {
        this.status = OrderStatus.ASSIGNED;
        this.assignedDriverId = driverId;
    }

    void pickUp()   { this.status = OrderStatus.PICKED_UP; }
    void deliver()  { this.status = OrderStatus.DELIVERED; }

    void cancel() {
        this.status = OrderStatus.CANCELED;
        this.assignedDriverId = null;
    }
}

