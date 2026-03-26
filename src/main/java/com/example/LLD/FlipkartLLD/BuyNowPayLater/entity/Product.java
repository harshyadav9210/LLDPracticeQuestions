package com.example.LLD.FlipkartLLD.BuyNowPayLater.entity;

public class Product {
    private final String name;
    private int count;
    private long price;

    public Product(String name, int count, long price) {
        this.name = name;
        this.count = count;
        this.price = price;
    }

    public String getName()  { return name; }
    public int getCount()    { return count; }
    public long getPrice()   { return price; }

    public void addCount(int additional) { this.count += additional; }
    public void setPrice(long price)     { this.price = price; }
    public void deductCount(int qty)     { this.count -= qty; }

    public String toDisplayString() {
        return name + "," + count + "," + price;
    }
}

