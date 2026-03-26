package com.example.LLD.FlipkartLLD.BuyNowPayLater.repository;

import com.example.LLD.FlipkartLLD.BuyNowPayLater.entity.BNPLUser;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {
    private final Map<String, BNPLUser> users = new HashMap<>();

    public void addIfAbsent(BNPLUser user) {
        users.putIfAbsent(user.getName(), user);
    }

    public BNPLUser get(String name) {
        return users.get(name);
    }

    public boolean exists(String name) {
        return users.containsKey(name);
    }
}

