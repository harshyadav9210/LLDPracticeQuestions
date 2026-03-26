package com.example.LLD.FlipkartLLD.FlipkartWallet;

class Transaction {
    private final long timestamp;
    private final TransactionType type;
    private final String counterparty;
    private final long amount;

    Transaction(long timestamp, TransactionType type, String counterparty, long amount) {
        this.timestamp = timestamp;
        this.type = type;
        this.counterparty = counterparty;
        this.amount = amount;
    }

    long getTimestamp()         { return timestamp; }
    TransactionType getType()  { return type; }
    String getCounterparty()   { return counterparty; }
    long getAmount()           { return amount; }

    String toDisplayString() {
        return "time=" + timestamp + "|type=" + type + "|counterparty=" + counterparty + "|amount=" + amount;
    }
}

