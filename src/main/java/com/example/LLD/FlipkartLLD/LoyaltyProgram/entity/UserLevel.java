package com.example.LLD.FlipkartLLD.LoyaltyProgram.entity;

public enum UserLevel {
    BRONZE(0, 499, 10.0, 0.05, 200.0),
    SILVER(500, 999, 12.5, 0.10, 500.0),
    GOLD(1000, Integer.MAX_VALUE, 15.0, 0.15, 1000.0);

    private final int minPoints;
    private final int maxPoints;
    private final double earnRate;          // points per ₹100
    private final double maxRedeemPercent;  // fraction of order amount
    private final double maxRedeemPoints;   // absolute cap

    UserLevel(int minPoints, int maxPoints, double earnRate, double maxRedeemPercent, double maxRedeemPoints) {
        this.minPoints = minPoints;
        this.maxPoints = maxPoints;
        this.earnRate = earnRate;
        this.maxRedeemPercent = maxRedeemPercent;
        this.maxRedeemPoints = maxRedeemPoints;
    }

    public double getEarnRate()         { return earnRate; }
    public double getMaxRedeemPercent() { return maxRedeemPercent; }
    public double getMaxRedeemPoints()  { return maxRedeemPoints; }

    public static UserLevel fromPoints(double points) {
        for (UserLevel level : values()) {
            if (points >= level.minPoints && points <= level.maxPoints) return level;
        }
        return BRONZE;
    }
}
