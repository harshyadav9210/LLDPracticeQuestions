package com.example.LLD.FlipkartLLD.BuyNowPayLater.entity;

public class BNPLUser {
    private final String name;
    private final long creditLimit;
    private boolean blacklisted;

    public BNPLUser(String name, long creditLimit) {
        this.name = name;
        this.creditLimit = creditLimit;
        this.blacklisted = false;
    }

    public String getName()        { return name; }
    public long getCreditLimit()   { return creditLimit; }
    public boolean isBlacklisted() { return blacklisted; }

    public void setBlacklisted(boolean val) { this.blacklisted = val; }
}

