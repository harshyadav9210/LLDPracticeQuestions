package com.example.LLD.FlipkartLLD.FlipkartWallet;

import java.util.List;

public class WalletApp {
    public static void main(String[] args) {
        FlipkartWallet wallet = new FlipkartWallet(List.of("user-1", "user-2"));

        // === Example 1: Load, Send, Balance, History ===
        System.out.println("=== Example 1 ===");
        System.out.println("load 500:   " + wallet.loadMoney("user-1", 500, "UPI", 1000));              // true
        System.out.println("send 200:   " + wallet.sendMoney("user-1", "user-2", 200, 1010));           // true
        System.out.println("send 400:   " + wallet.sendMoney("user-1", "user-2", 400, 1020));           // false (300 < 400)
        System.out.println("bal user-1: " + wallet.getBalance("user-1"));                                // 300
        System.out.println("bal user-2: " + wallet.getBalance("user-2"));                                // 200

        System.out.println("\nuser-1 all by time:");
        wallet.getTransactionHistory("user-1", "time", "all").forEach(System.out::println);
        // time=1000|type=LOAD|counterparty=UPI|amount=500
        // time=1010|type=SEND|counterparty=user-2|amount=200

        System.out.println("\nuser-2 receive by time:");
        wallet.getTransactionHistory("user-2", "time", "receive").forEach(System.out::println);
        // time=1010|type=RECEIVE|counterparty=user-1|amount=200

        // === Example 2: Sort by amount ===
        System.out.println("\n=== Example 2 ===");
        System.out.println("load 50:    " + wallet.loadMoney("user-1", 50, "CreditCard", 1030));        // true
        System.out.println("bal user-1: " + wallet.getBalance("user-1"));                                // 350

        System.out.println("\nuser-1 all by amount (desc):");
        wallet.getTransactionHistory("user-1", "amount", "all").forEach(System.out::println);
        // amount=500, amount=200, amount=50

        // === Example 3: Filter send/receive ===
        System.out.println("\n=== Example 3 ===");
        System.out.println("load 1000:  " + wallet.loadMoney("user-1", 1000, "DebitCard", 2000));       // true
        System.out.println("send 700:   " + wallet.sendMoney("user-1", "user-2", 700, 2010));           // true
        System.out.println("bal user-1: " + wallet.getBalance("user-1"));                                // 650
        System.out.println("bal user-2: " + wallet.getBalance("user-2"));                                // 900

        System.out.println("\nuser-1 send by time:");
        wallet.getTransactionHistory("user-1", "time", "send").forEach(System.out::println);
        // time=1010 SEND, time=2010 SEND

        System.out.println("\nuser-2 receive by time:");
        wallet.getTransactionHistory("user-2", "time", "receive").forEach(System.out::println);
        // time=1010 RECEIVE, time=2010 RECEIVE

        // === Edge cases ===
        System.out.println("\n=== Edge Cases ===");
        System.out.println("invalid user bal:  " + wallet.getBalance("ghost"));                          // -1
        System.out.println("invalid user load: " + wallet.loadMoney("ghost", 100, "UPI", 3000));         // false
        System.out.println("zero amount load:  " + wallet.loadMoney("user-1", 0, "UPI", 3000));          // false
        System.out.println("invalid user hist: " + wallet.getTransactionHistory("ghost", "time", "all"));// []
    }
}

