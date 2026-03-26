package com.example.LLD.FlipkartLLD.BuyNowPayLater.repository;

import com.example.LLD.FlipkartLLD.BuyNowPayLater.entity.Product;

import java.util.*;

public class InventoryRepository {
    private final TreeMap<String, Product> products = new TreeMap<>();   // sorted by name

    public void addOrMerge(String name, int count, long price) {
        Product existing = products.get(name);
        if (existing != null) {
            existing.addCount(count);
            existing.setPrice(price);
        } else {
            products.put(name, new Product(name, count, price));
        }
    }

    public Product get(String name) {
        return products.get(name);
    }

    public List<String> viewAll() {
        List<String> result = new ArrayList<>();
        for (Product p : products.values()) {
            result.add(p.toDisplayString());
        }
        return result;
    }

    public void deduct(String name, int quantity) {
        Product p = products.get(name);
        if (p != null) p.deductCount(quantity);
    }
}

