package com.example.LLD.FlipkartLLD.OrderInventory.repository;

import com.example.LLD.FlipkartLLD.OrderInventory.entity.Seller;

import java.util.concurrent.ConcurrentHashMap;

public class SellerRepository {
    private final ConcurrentHashMap<String, Seller> sellers = new ConcurrentHashMap<>();

    public void add(Seller seller) {
        sellers.put(seller.getSellerId(), seller);
    }

    public Seller get(String sellerId) {
        return sellers.get(sellerId);
    }

    public boolean exists(String sellerId) {
        return sellers.containsKey(sellerId);
    }
}

