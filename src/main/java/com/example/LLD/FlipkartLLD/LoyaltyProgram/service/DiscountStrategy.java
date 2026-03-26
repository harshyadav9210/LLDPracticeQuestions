package com.example.LLD.FlipkartLLD.LoyaltyProgram.service;

import com.example.LLD.FlipkartLLD.LoyaltyProgram.entity.LoyaltyUser;

/**
 * Strategy for computing personalized discount on a purchase.
 * New discount types can be added by implementing this interface.
 */
public interface DiscountStrategy {
    /**
     * @param user             the user making the purchase
     * @param amountAfterRedeem amount after points redemption
     * @return discount amount (0 if not eligible)
     */
    double computeDiscount(LoyaltyUser user, double amountAfterRedeem);
}

