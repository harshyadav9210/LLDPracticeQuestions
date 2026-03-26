package com.example.LLD.FlipkartLLD.OrderInventory.repository;

import com.example.LLD.FlipkartLLD.OrderInventory.entity.Order;

import java.util.concurrent.ConcurrentHashMap;

public class OrderRepository {
    private final ConcurrentHashMap<String, Order> orders = new ConcurrentHashMap<>();

    public void add(Order order) {
        orders.put(order.getOrderId(), order);
    }

    public Order get(String orderId) {
        return orders.get(orderId);
    }

    public boolean exists(String orderId) {
        return orders.containsKey(orderId);
    }
}

