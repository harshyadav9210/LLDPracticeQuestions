package com.example.LLD.FlipkartLLD.LibraryManagement.repository;

import com.example.LLD.FlipkartLLD.LibraryManagement.entity.User;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {
    private final Map<String, User> users = new HashMap<>();

    public void add(User user) {
        users.put(user.getUserId(), user);
    }

    public User get(String userId) {
        return users.get(userId);
    }

    public boolean exists(String userId) {
        return users.containsKey(userId);
    }

    public void remove(String userId) {
        users.remove(userId);
    }
}

