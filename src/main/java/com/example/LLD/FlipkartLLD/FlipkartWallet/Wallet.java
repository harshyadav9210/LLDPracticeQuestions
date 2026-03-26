package com.example.LLD.FlipkartLLD.FlipkartWallet;

import java.util.ArrayList;
import java.util.List;

class Wallet {
    private final String userId;
    private long balance;
    private final List<Transaction> transactions;

    Wallet(String userId) {
        this.userId = userId;
        this.balance = 0;
        this.transactions = new ArrayList<>();
    }

    String getUserId()                  { return userId; }
    long getBalance()                   { return balance; }
    List<Transaction> getTransactions() { return transactions; }

    void credit(long amount)    { balance += amount; }
    void debit(long amount)     { balance -= amount; }

    void addTransaction(Transaction tx) { transactions.add(tx); }
}

