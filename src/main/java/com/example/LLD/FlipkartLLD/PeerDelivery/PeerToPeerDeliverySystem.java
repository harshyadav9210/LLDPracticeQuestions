package com.example.LLD.FlipkartLLD.PeerDelivery;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

class PeerToPeerDeliverySystem {
    private final Map<String, Order> orders = new HashMap<>();
    private final Map<String, Driver> drivers = new HashMap<>();
    private final Set<String> validCustomerIds;
    private final Set<String> validItemIds;
    private final TreeSet<String> availableDrivers;        // sorted → first() = lex lowest
    private final Queue<String> pendingOrders = new LinkedList<>();  // FIFO
    private final ReentrantLock lock = new ReentrantLock();

    PeerToPeerDeliverySystem(int totalUsers, int totalDrivers, List<String> deliverableItemIds) {
        this.validCustomerIds = new HashSet<>();
        for (int i = 0; i < totalUsers; i++) {
            validCustomerIds.add("user-" + i);
        }

        this.validItemIds = new HashSet<>(deliverableItemIds);

        this.availableDrivers = new TreeSet<>();
        for (int i = 0; i < totalDrivers; i++) {
            String driverId = "dv-" + i;
            drivers.put(driverId, new Driver(driverId));
            availableDrivers.add(driverId);
        }
    }

    // --------- CREATE ORDER ---------

    String createOrder(String orderId, String customerId, String itemId) {
        lock.lock();
        try {
            if (!validCustomerIds.contains(customerId)) return "INVALID";
            if (!validItemIds.contains(itemId)) return "INVALID";
            if (orders.containsKey(orderId)) return "INVALID";

            Order order = new Order(orderId, customerId, itemId);
            orders.put(orderId, order);

            // Auto-assign if driver available, else queue
            if (!availableDrivers.isEmpty()) {
                String driverId = availableDrivers.pollFirst();     // lex lowest
                order.assign(driverId);
                drivers.get(driverId).assignOrder(orderId);
                return "ACCEPTED";
            } else {
                pendingOrders.offer(orderId);
                return "PENDING";
            }
        } finally {
            lock.unlock();
        }
    }

    // --------- CANCEL ORDER ---------

    String cancelOrder(String orderId) {
        lock.lock();
        try {
            Order order = orders.get(orderId);
            if (order == null) return "ERROR";

            OrderStatus status = order.getStatus();

            // Can only cancel CREATED or ASSIGNED (not PICKED_UP, DELIVERED, or already CANCELED)
            if (status != OrderStatus.CREATED && status != OrderStatus.ASSIGNED) return "ERROR";

            // If assigned, free the driver
            if (status == OrderStatus.ASSIGNED) {
                String driverId = order.getAssignedDriverId();
                drivers.get(driverId).freeUp();
                availableDrivers.add(driverId);
            }

            order.cancel();

            // Freed driver may serve a pending order
            tryAssignPendingOrders();

            return "CANCELED";
        } finally {
            lock.unlock();
        }
    }

    // --------- PICK UP ORDER ---------

    String pickUpOrder(String driverId, String orderId) {
        lock.lock();
        try {
            Order order = orders.get(orderId);
            Driver driver = drivers.get(driverId);
            if (order == null || driver == null) return "ERROR";
            if (order.getStatus() != OrderStatus.ASSIGNED) return "ERROR";
            if (!driverId.equals(order.getAssignedDriverId())) return "ERROR";

            order.pickUp();
            return "PICKED_UP";
        } finally {
            lock.unlock();
        }
    }

    // --------- DELIVER ORDER ---------

    String deliverOrder(String driverId, String orderId) {
        lock.lock();
        try {
            Order order = orders.get(orderId);
            Driver driver = drivers.get(driverId);
            if (order == null || driver == null) return "ERROR";
            if (order.getStatus() != OrderStatus.PICKED_UP) return "ERROR";
            if (!driverId.equals(order.getAssignedDriverId())) return "ERROR";

            order.deliver();

            // Free driver and auto-assign next pending order
            driver.freeUp();
            availableDrivers.add(driverId);
            tryAssignPendingOrders();

            return "DELIVERED";
        } finally {
            lock.unlock();
        }
    }

    // --------- QUERIES ---------

    String getOrderStatus(String orderId) {
        lock.lock();
        try {
            Order order = orders.get(orderId);
            if (order == null) return "ERROR";
            return order.getStatus().name();
        } finally {
            lock.unlock();
        }
    }

    String getDriverStatus(String driverId) {
        lock.lock();
        try {
            Driver driver = drivers.get(driverId);
            if (driver == null) return "ERROR";
            return driver.getStatus();
        } finally {
            lock.unlock();
        }
    }

    // --------- AUTO-ASSIGN: lex-lowest available driver → oldest pending order ---------

    private void tryAssignPendingOrders() {
        while (!availableDrivers.isEmpty() && !pendingOrders.isEmpty()) {
            String orderId = pendingOrders.poll();
            Order order = orders.get(orderId);

            // Skip canceled orders (lazy deletion from queue)
            if (order.getStatus() == OrderStatus.CANCELED) continue;

            String driverId = availableDrivers.pollFirst();
            order.assign(driverId);
            drivers.get(driverId).assignOrder(orderId);
        }
    }
}

