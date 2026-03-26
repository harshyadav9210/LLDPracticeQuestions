package com.example.LLD.FlipkartLLD.FlipkartWallet;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

class FlipkartWallet {
    private final Map<String, Wallet> wallets = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    FlipkartWallet(List<String> registeredUserIds) {
        for (String id : registeredUserIds) {
            wallets.put(id, new Wallet(id));
        }
    }

    // --------- LOAD MONEY ---------

    boolean loadMoney(String userId, long amount, String source, long timestamp) {
        lock.lock();
        try {
            Wallet wallet = wallets.get(userId);
            if (wallet == null || amount <= 0) return false;

            Transaction tx = new Transaction(timestamp, TransactionType.LOAD, source, amount);
            wallet.addTransaction(tx);
            wallet.credit(amount);
            return true;
        } finally {
            lock.unlock();
        }
    }

    // --------- SEND MONEY ---------

    boolean sendMoney(String fromUserId, String toUserId, long amount, long timestamp) {
        lock.lock();
        try {
            Wallet sender = wallets.get(fromUserId);
            Wallet receiver = wallets.get(toUserId);
            if (sender == null || receiver == null || amount <= 0) return false;
            if (sender.getBalance() < amount) return false;

            // SEND (debit) for sender
            sender.addTransaction(new Transaction(timestamp, TransactionType.SEND, toUserId, amount));
            sender.debit(amount);

            // RECEIVE (credit) for receiver
            receiver.addTransaction(new Transaction(timestamp, TransactionType.RECEIVE, fromUserId, amount));
            receiver.credit(amount);

            return true;
        } finally {
            lock.unlock();
        }
    }

    // --------- GET BALANCE ---------

    long getBalance(String userId) {
        lock.lock();
        try {
            Wallet wallet = wallets.get(userId);
            if (wallet == null) return -1;
            return wallet.getBalance();
        } finally {
            lock.unlock();
        }
    }

    // --------- GET TRANSACTION HISTORY (filter + sort) ---------

    List<String> getTransactionHistory(String userId, String sortBy, String filterBy) {
        lock.lock();
        try {
            Wallet wallet = wallets.get(userId);
            if (wallet == null) return new ArrayList<>();

            // Filter
            List<Transaction> filtered = new ArrayList<>();
            for (Transaction tx : wallet.getTransactions()) {
                if (matchesFilter(tx, filterBy)) {
                    filtered.add(tx);
                }
            }

            // Sort (Java list sort is stable — same-timestamp entries keep insertion order)
            filtered.sort((a, b) -> {
                if ("amount".equals(sortBy)) {
                    return Long.compare(b.getAmount(), a.getAmount());      // descending
                } else {    // "time"
                    return Long.compare(a.getTimestamp(), b.getTimestamp()); // ascending
                }
            });

            // Convert to display strings
            List<String> result = new ArrayList<>();
            for (Transaction tx : filtered) {
                result.add(tx.toDisplayString());
            }
            return result;
        } finally {
            lock.unlock();
        }
    }

    private boolean matchesFilter(Transaction tx, String filterBy) {
        if ("send".equals(filterBy)) return tx.getType() == TransactionType.SEND;
        if ("receive".equals(filterBy)) return tx.getType() == TransactionType.RECEIVE;
        return true;    // "all" → LOAD, SEND, RECEIVE
    }
}

