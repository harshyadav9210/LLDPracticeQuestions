package com.example.LLD.FlipkartLLD.GymFitness.service;

import com.example.LLD.FlipkartLLD.GymFitness.entity.User;
import com.example.LLD.FlipkartLLD.GymFitness.repository.UserRepository;

public class UserService {
    private final UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public String registerUser(String userId, String name) {
        if (userRepo.exists(userId)) return "USER_ALREADY_EXISTS";
        userRepo.put(userId, new User(userId, name));
        return "SUCCESS";
    }

    public User get(String userId) { return userRepo.get(userId); }
    public boolean exists(String userId) { return userRepo.exists(userId); }
}

