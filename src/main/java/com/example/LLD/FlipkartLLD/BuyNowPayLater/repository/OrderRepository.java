package com.example.LLD.FlipkartLLD.BuyNowPayLater.repository;

import com.example.LLD.FlipkartLLD.BuyNowPayLater.entity.Order;

import java.util.*;

public class OrderRepository {
    private final Map<String, Order> orders = new HashMap<>();

    public void add(Order order) {
        orders.put(order.getOrderId(), order);
    }

    public Order get(String orderId) {
        return orders.get(orderId);
    }

    public boolean exists(String orderId) {
        return orders.containsKey(orderId);
    }

    public List<Order> getByUser(String userId) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            if (order.getUserId().equals(userId)) {
                result.add(order);
            }
        }
        return result;
    }
}

