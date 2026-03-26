package com.example.LLD.FlipkartLLD.LoyaltyProgram.service;

import com.example.LLD.FlipkartLLD.LoyaltyProgram.entity.LoyaltyUser;
import com.example.LLD.FlipkartLLD.LoyaltyProgram.entity.UserLevel;
import com.example.LLD.FlipkartLLD.LoyaltyProgram.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

public class LoyaltyService {
    private final UserRepository userRepo;
    private final DiscountStrategy discountStrategy;

    public LoyaltyService(UserRepository userRepo, DiscountStrategy discountStrategy) {
        this.userRepo = userRepo;
        this.discountStrategy = discountStrategy;
    }

    // --------- ONBOARD ---------

    public String onboard(String userName) {
        if (userRepo.exists(userName)) return "USER_ALREADY_EXISTS," + userName;
        userRepo.add(new LoyaltyUser(userName));
        return "ONBOARDED," + userName;
    }

    // --------- PURCHASE ---------

    public String purchase(String userName, double orderAmount, double pointsToRedeem, boolean applyDiscount) {
        LoyaltyUser user = userRepo.get(userName);
        if (user == null) return "USER_NOT_FOUND";
        if (orderAmount <= 0) return "INVALID_ORDER_AMOUNT";
        if (pointsToRedeem < 0) return "INVALID_REDEEM_POINTS";
        if (pointsToRedeem > user.getPoints()) return "NOT_ENOUGH_POINTS";

        // Redemption limit check — all rules live on the enum
        UserLevel level = user.getLevel();
        double maxByPercent = level.getMaxRedeemPercent() * orderAmount;
        double maxByCap = level.getMaxRedeemPoints();
        double maxRedeemable = Math.min(maxByPercent, maxByCap);

        if (pointsToRedeem > maxRedeemable) return "REDEMPTION_LIMIT_EXCEEDED";

        // Amount after redemption
        double amountAfterRedemption = orderAmount - pointsToRedeem;

        // Discount via strategy
        double discountAmount = 0;
        boolean discountApplied = false;
        if (applyDiscount) {
            discountAmount = discountStrategy.computeDiscount(user, amountAfterRedemption);
            if (discountAmount > 0) discountApplied = true;
        }

        // Final payable
        double finalPayable = round(amountAfterRedemption - discountAmount);

        // Points earned on finalPayable
        double pointsEarned = round((finalPayable / 100.0) * level.getEarnRate());

        // --- Update user state ---
        user.deductPoints(pointsToRedeem);
        user.addPoints(pointsEarned);
        user.incrementOrderCount();
        user.addToTotalSpent(finalPayable);

        // Discount cycle tracking
        user.addToDiscountCycle(finalPayable);
        if (discountApplied) {
            user.resetDiscountCycle();
        }

        user.refreshLevel();

        return "PURCHASE_SUCCESS,"
                + round(pointsToRedeem) + ","
                + round(discountAmount) + ","
                + round(pointsEarned) + ","
                + round(finalPayable) + ","
                + round(user.getPoints()) + ","
                + user.getLevel() + ","
                + user.getOrderCount();
    }

    // --------- GET USER STATS ---------

    public List<String> getUserStats(String userName) {
        LoyaltyUser user = userRepo.get(userName);
        if (user == null) return List.of("USER_NOT_FOUND," + userName);

        List<String> stats = new ArrayList<>();
        stats.add("USER," + userName);
        stats.add("POINTS," + round(user.getPoints()));
        stats.add("LEVEL," + user.getLevel());
        stats.add("ORDERS," + user.getOrderCount());
        stats.add("TOTAL_SPENT," + round(user.getTotalSpent()));
        return stats;
    }

    private double round(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
