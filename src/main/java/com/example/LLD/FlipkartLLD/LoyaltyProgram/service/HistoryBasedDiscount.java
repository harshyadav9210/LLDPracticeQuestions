package com.example.LLD.FlipkartLLD.LoyaltyProgram.service;

import com.example.LLD.FlipkartLLD.LoyaltyProgram.entity.LoyaltyUser;

/**
 * Personalized discount based on purchase history since last discount.
 * > 3 orders → 5%, totalSpent > ₹10000 → 10%, both → 12%.
 * Capped at ₹5000.
 */
public class HistoryBasedDiscount implements DiscountStrategy {
    private static final double CAP = 5000.0;

    @Override
    public double computeDiscount(LoyaltyUser user, double amountAfterRedeem) {
        boolean ordersEligible = user.getOrdersSinceLastDiscount() > 3;
        boolean spendingEligible = user.getSpentSinceLastDiscount() > 10000;

        double percent;
        if (ordersEligible && spendingEligible) percent = 0.12;
        else if (spendingEligible)              percent = 0.10;
        else if (ordersEligible)                percent = 0.05;
        else                                    return 0;

        double discount = Math.round(amountAfterRedeem * percent * 100.0) / 100.0;
        return Math.min(discount, CAP);
    }
}

