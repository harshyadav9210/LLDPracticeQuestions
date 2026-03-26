package com.example.LLD.FlipkartLLD.LoyaltyProgram.repository;

import com.example.LLD.FlipkartLLD.LoyaltyProgram.entity.LoyaltyUser;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {
    private final Map<String, LoyaltyUser> users = new HashMap<>();

    public void add(LoyaltyUser user) {
        users.put(user.getUserName(), user);
    }

    public LoyaltyUser get(String userName) {
        return users.get(userName);
    }

    public boolean exists(String userName) {
        return users.containsKey(userName);
    }
}

