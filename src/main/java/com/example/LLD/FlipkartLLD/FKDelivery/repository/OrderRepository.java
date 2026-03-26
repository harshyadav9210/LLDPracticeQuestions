package com.example.LLD.FlipkartLLD.FKDelivery.repository;

import com.example.LLD.FlipkartLLD.FKDelivery.entity.Order;

import java.util.*;

public class OrderRepository {
    private final Map<String, Order> orders = new LinkedHashMap<>();

    public boolean exists(String orderName) {
        return orders.containsKey(orderName);
    }

    public void add(Order order) {
        orders.put(order.getOrderName(), order);
    }

    public List<Order> getPendingOrders() {
        List<Order> pending = new ArrayList<>();
        for (Order o : orders.values()) {
            if (!o.isDelivered()) pending.add(o);
        }
        return pending;
    }
}

