package com.example.LLD.FlipkartLLD.BuyNowPayLater.service;

import com.example.LLD.FlipkartLLD.BuyNowPayLater.entity.*;
import com.example.LLD.FlipkartLLD.BuyNowPayLater.repository.*;

import java.util.*;

public class BNPLService {
    private final InventoryService inventoryService;
    private final UserService userService;
    private final OrderRepository orderRepo;

    public BNPLService(InventoryService inventoryService, UserService userService, OrderRepository orderRepo) {
        this.inventoryService = inventoryService;
        this.userService = userService;
        this.orderRepo = orderRepo;
    }

    // --------- BUY ---------

    public boolean buy(String orderId, String user, List<String> itemsWithQuantity, int purchaseDay) {
        if (!userService.exists(user)) return false;
        if (orderRepo.exists(orderId)) return false;
        if (purchaseDay < 0) return false;

        TreeMap<String, Integer> items = new TreeMap<>();
        for (String entry : itemsWithQuantity) {
            String[] parts = entry.split(",", 2);
            String itemName = parts[0];
            int quantity = Integer.parseInt(parts[1]);
            if (quantity <= 0) return false;
            items.merge(itemName, quantity, Integer::sum);
        }

        if (!inventoryService.validateStock(items)) return false;
        if (isBlacklisted(user, purchaseDay)) return false;

        long orderTotal = inventoryService.computeTotal(items);
        if (orderTotal > getAvailableCredit(user)) return false;

        Order order = new Order(orderId, user, items, purchaseDay, orderTotal);
        orderRepo.add(order);
        inventoryService.deductStock(items);

        return true;
    }

    // --------- CLEAR DUES ---------

    public void clearDues(String user, List<String> orderIdsToClear, int clearingDay) {
        for (String orderId : orderIdsToClear) {
            Order order = orderRepo.get(orderId);
            if (order == null) continue;
            if (!order.getUserId().equals(user)) continue;
            if (order.isCleared()) continue;
            order.clearDue();
        }
    }

    // --------- ACCOUNT SUMMARY ---------

    public List<String> accountSummary(String user, int asOfDay) {
        List<String> result = new ArrayList<>();

        result.add("CREDIT_AVAILABLE," + getAvailableCredit(user));

        List<Order> orders = orderRepo.getByUser(user);
        orders.sort((a, b) -> {
            if (a.getPurchaseDay() != b.getPurchaseDay())
                return Integer.compare(b.getPurchaseDay(), a.getPurchaseDay());
            return a.getOrderId().compareTo(b.getOrderId());
        });

        for (Order order : orders) {
            String itemsStr = order.getItemsDisplay();

            result.add("ORDER," + order.getOrderId() + "," + order.getPurchaseDay()
                    + "," + order.getTotalAmount() + "," + itemsStr);

            if (order.getPendingAmount() > 0 && order.getPurchaseDay() <= asOfDay) {
                String status = (asOfDay <= order.getDueDay()) ? "PENDING" : "DELAYED";
                result.add("DUE," + order.getOrderId() + "," + order.getPurchaseDay()
                        + "," + order.getDueDay() + "," + order.getPendingAmount()
                        + "," + status + "," + itemsStr);
            }
        }

        return result;
    }

    // --------- IS BLACKLISTED (public, computes order stats then delegates to UserService) ---------

    public boolean isBlacklisted(String user, int asOfDay) {
        List<Order> orders = orderRepo.getByUser(user);

        int defaultCount = 0;
        long totalPending = 0;
        for (Order order : orders) {
            if (order.getPendingAmount() > 0) {
                totalPending += order.getPendingAmount();
                if (asOfDay > order.getDueDay()) {
                    defaultCount++;
                }
            }
        }

        return userService.isBlacklisted(user, defaultCount, totalPending);
    }

    // --------- AVAILABLE CREDIT (computed from orders) ---------

    public long getAvailableCredit(String user) {
        long creditLimit = userService.getCreditLimit(user);
        long totalPending = 0;
        for (Order order : orderRepo.getByUser(user)) {
            totalPending += order.getPendingAmount();
        }
        return creditLimit - totalPending;
    }
}
