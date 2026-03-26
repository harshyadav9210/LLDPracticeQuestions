package com.example.LLD.FlipkartLLD.GymFitness.repository;

import com.example.LLD.FlipkartLLD.GymFitness.entity.User;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {
    private final Map<String, User> users = new HashMap<>();

    public void put(String userId, User user) { users.put(userId, user); }
    public User get(String userId)            { return users.get(userId); }
    public boolean exists(String userId)      { return users.containsKey(userId); }
}

