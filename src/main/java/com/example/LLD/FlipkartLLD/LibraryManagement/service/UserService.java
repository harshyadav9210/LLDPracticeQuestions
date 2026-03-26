package com.example.LLD.FlipkartLLD.LibraryManagement.service;

import com.example.LLD.FlipkartLLD.LibraryManagement.entity.User;
import com.example.LLD.FlipkartLLD.LibraryManagement.repository.UserRepository;

public class UserService {
    private final UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public String registerUser(String userId, String name) {
        if (userId == null || userId.isEmpty() || name == null || name.isEmpty()) return "INVALID_INPUT";
        if (userRepo.exists(userId)) return "USER_ALREADY_EXISTS";
        userRepo.add(new User(userId, name));
        return "SUCCESS";
    }

    public boolean exists(String userId) {
        return userRepo.exists(userId);
    }

    public void remove(String userId) {
        userRepo.remove(userId);
    }
}

