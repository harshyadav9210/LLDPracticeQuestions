package com.example.LLD.FlipkartLLD.LibraryManagement.repository;

import java.util.*;

/**
 * Tracks borrow state: who has which book, who is waitlisted where.
 * Reverse indices for O(1) lookups by userId.
 */
public class BorrowRepository {
    private final Map<String, Set<String>> userIssuedBooks = new HashMap<>();     // userId → bookIds
    private final Map<String, Set<String>> userWaitlistedBooks = new HashMap<>(); // userId → bookIds

    // --- Issued books tracking ---

    public void addIssued(String userId, String bookId) {
        userIssuedBooks.computeIfAbsent(userId, k -> new HashSet<>()).add(bookId);
    }

    public void removeIssued(String userId, String bookId) {
        Set<String> set = userIssuedBooks.get(userId);
        if (set != null) {
            set.remove(bookId);
            if (set.isEmpty()) userIssuedBooks.remove(userId);
        }
    }

    public boolean hasIssuedBooks(String userId) {
        return !userIssuedBooks.getOrDefault(userId, Set.of()).isEmpty();
    }

    public Set<String> getIssuedBooks(String userId) {
        return userIssuedBooks.getOrDefault(userId, Set.of());
    }

    // --- Waitlisted books tracking ---

    public void addWaitlisted(String userId, String bookId) {
        userWaitlistedBooks.computeIfAbsent(userId, k -> new HashSet<>()).add(bookId);
    }

    public void removeWaitlisted(String userId, String bookId) {
        Set<String> set = userWaitlistedBooks.get(userId);
        if (set != null) {
            set.remove(bookId);
            if (set.isEmpty()) userWaitlistedBooks.remove(userId);
        }
    }

    public boolean hasWaitlistedBooks(String userId) {
        return !userWaitlistedBooks.getOrDefault(userId, Set.of()).isEmpty();
    }
}

