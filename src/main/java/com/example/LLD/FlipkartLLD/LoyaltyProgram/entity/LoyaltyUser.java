package com.example.LLD.FlipkartLLD.LoyaltyProgram.entity;

public class LoyaltyUser {
    private final String userName;
    private double points;
    private UserLevel level;
    private int orderCount;
    private double totalSpent;

    // Discount cycle tracking: orders and spending SINCE last discount was applied
    private int ordersSinceLastDiscount;
    private double spentSinceLastDiscount;

    public LoyaltyUser(String userName) {
        this.userName = userName;
        this.points = 0;
        this.level = UserLevel.BRONZE;
        this.orderCount = 0;
        this.totalSpent = 0;
        this.ordersSinceLastDiscount = 0;
        this.spentSinceLastDiscount = 0;
    }

    // --- Getters ---
    public String getUserName()              { return userName; }
    public double getPoints()                { return points; }
    public UserLevel getLevel()                 { return level; }
    public int getOrderCount()               { return orderCount; }
    public double getTotalSpent()            { return totalSpent; }
    public int getOrdersSinceLastDiscount()  { return ordersSinceLastDiscount; }
    public double getSpentSinceLastDiscount() { return spentSinceLastDiscount; }

    // --- Mutators ---
    public void addPoints(double pts)        { this.points += pts; }
    public void deductPoints(double pts)     { this.points -= pts; }
    public void incrementOrderCount()        { this.orderCount++; }
    public void addToTotalSpent(double amt)  { this.totalSpent += amt; }

    public void addToDiscountCycle(double amt) {
        this.ordersSinceLastDiscount++;
        this.spentSinceLastDiscount += amt;
    }

    public void resetDiscountCycle() {
        this.ordersSinceLastDiscount = 0;
        this.spentSinceLastDiscount = 0;
    }

    public void refreshLevel() {
        this.level = UserLevel.fromPoints(this.points);
    }
}

