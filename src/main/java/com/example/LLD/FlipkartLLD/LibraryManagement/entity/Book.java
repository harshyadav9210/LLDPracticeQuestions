package com.example.LLD.FlipkartLLD.LibraryManagement.entity;

import java.util.*;

public class Book {
    private final String bookId;
    private final String title;
    private final String author;
    private int totalCopies;
    private int availableCopies;
    private final Map<String, Integer> issuedCopies;    // userId → borrowDay
    private final Set<String> heldForUsers;              // userIds with a held copy
    private final Queue<String> waitlist;                 // FIFO

    public Book(String bookId, String title, String author, int copies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.totalCopies = copies;
        this.availableCopies = copies;
        this.issuedCopies = new HashMap<>();
        this.heldForUsers = new HashSet<>();
        this.waitlist = new LinkedList<>();
    }

    // --- Getters ---
    public String getBookId()       { return bookId; }
    public String getTitle()        { return title; }
    public String getAuthor()       { return author; }
    public int getAvailableCopies() { return availableCopies; }

    public Set<String> getIssuedUserIds() { return issuedCopies.keySet(); }

    // --- Copy management ---
    public void addCopies(int n) {
        totalCopies += n;
        availableCopies += n;
    }

    // --- State checks ---
    public boolean isIssuedTo(String userId)  { return issuedCopies.containsKey(userId); }
    public boolean isHeldFor(String userId)   { return heldForUsers.contains(userId); }
    public boolean isInWaitlist(String userId) { return waitlist.contains(userId); }
    public boolean hasAvailableCopy()          { return availableCopies > 0; }
    public boolean hasWaitlist()               { return !waitlist.isEmpty(); }
    public int getWaitlistSize()               { return waitlist.size(); }

    public int getBorrowDay(String userId) {
        return issuedCopies.getOrDefault(userId, -1);
    }

    // --- Issue operations ---

    /** Issue from available pool: available--, add to issued */
    public void issueFromAvailable(String userId, int day) {
        availableCopies--;
        issuedCopies.put(userId, day);
    }

    /** Issue from held: remove hold, add to issued (available unchanged) */
    public void issueFromHeld(String userId, int day) {
        heldForUsers.remove(userId);
        issuedCopies.put(userId, day);
    }

    /** Release issued copy, returns borrowDay */
    public int releaseIssue(String userId) {
        return issuedCopies.remove(userId);
    }

    // --- Waitlist operations ---
    public void addToWaitlist(String userId)      { waitlist.offer(userId); }
    public String dequeueWaitlist()               { return waitlist.poll(); }
    public void removeFromWaitlist(String userId) { waitlist.remove(userId); }

    // --- Hold operations ---
    public void holdFor(String userId) { heldForUsers.add(userId); }

    /** Return copy to available pool (when no waitlist) */
    public void incrementAvailable() { availableCopies++; }
}

