package com.example.LLD.FlipkartLLD.BuyNowPayLater.service;

import com.example.LLD.FlipkartLLD.BuyNowPayLater.entity.BNPLUser;
import com.example.LLD.FlipkartLLD.BuyNowPayLater.repository.UserRepository;

public class UserService {
    private final UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public void registerUser(String user, int creditLimit) {
        userRepo.addIfAbsent(new BNPLUser(user, creditLimit));
    }

    public BNPLUser getUser(String user) {
        return userRepo.get(user);
    }

    public boolean exists(String user) {
        return userRepo.exists(user);
    }

    public long getCreditLimit(String user) {
        BNPLUser u = userRepo.get(user);
        return u != null ? u.getCreditLimit() : 0;
    }

    /** Called by BNPLService which computes defaultCount and totalPending from orders. */
    public boolean isBlacklisted(String user, int defaultCount, long totalPending) {
        BNPLUser bnplUser = userRepo.get(user);
        if (bnplUser == null) return false;

        if (defaultCount >= 3) {
            bnplUser.setBlacklisted(true);
        }

        if (bnplUser.isBlacklisted() && totalPending == 0) {
            bnplUser.setBlacklisted(false);
        }

        return bnplUser.isBlacklisted();
    }
}
