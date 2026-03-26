package com.example.LLD.FlipkartLLD.LibraryManagement.service;

import com.example.LLD.FlipkartLLD.LibraryManagement.entity.Book;
import com.example.LLD.FlipkartLLD.LibraryManagement.repository.BookRepository;
import com.example.LLD.FlipkartLLD.LibraryManagement.repository.BorrowRepository;

import java.util.*;

public class LibraryService {
    private final BookRepository bookRepo;
    private final UserService userService;
    private final BorrowRepository borrowRepo;

    public LibraryService(BookRepository bookRepo, UserService userService, BorrowRepository borrowRepo) {
        this.bookRepo = bookRepo;
        this.userService = userService;
        this.borrowRepo = borrowRepo;
    }

    // --------- UNREGISTER USER ---------

    public String unregisterUser(String userId) {
        if (!userService.exists(userId)) return "USER_NOT_FOUND";
        if (borrowRepo.hasIssuedBooks(userId)) return "USER_HAS_ISSUED_BOOKS";
        if (borrowRepo.hasWaitlistedBooks(userId)) return "USER_IN_WAITLIST";
        userService.remove(userId);
        return "SUCCESS";
    }

    // --------- REQUEST BORROW ---------

    public String requestBorrow(String userId, String bookId, int requestDay) {
        if (!userService.exists(userId)) return "USER_NOT_FOUND";
        Book book = bookRepo.get(bookId);
        if (book == null) return "BOOK_NOT_FOUND";
        if (requestDay < 0) return "INVALID_DAY";
        if (book.isIssuedTo(userId)) return "ALREADY_ISSUED_TO_USER";
        if (book.isInWaitlist(userId)) return "ALREADY_WAITLISTED";

        // Copy held for this user → issue immediately
        if (book.isHeldFor(userId)) {
            book.issueFromHeld(userId, requestDay);
            borrowRepo.addIssued(userId, bookId);
            return "ISSUED";
        }

        // Available copy → issue immediately
        if (book.hasAvailableCopy()) {
            book.issueFromAvailable(userId, requestDay);
            borrowRepo.addIssued(userId, bookId);
            return "ISSUED";
        }

        // No copy available → waitlist
        book.addToWaitlist(userId);
        borrowRepo.addWaitlisted(userId, bookId);
        return "WAITLISTED," + book.getWaitlistSize();
    }

    // --------- RETURN BOOK ---------

    public String returnBook(String userId, String bookId, int returnDay) {
        if (!userService.exists(userId)) return "USER_NOT_FOUND";
        Book book = bookRepo.get(bookId);
        if (book == null) return "BOOK_NOT_FOUND";
        if (returnDay < 0) return "INVALID_DAY";
        if (!book.isIssuedTo(userId)) return "NOT_ISSUED_TO_USER";

        int borrowDay = book.getBorrowDay(userId);
        if (returnDay < borrowDay) return "INVALID_DAY";

        // Release the copy
        book.releaseIssue(userId);
        borrowRepo.removeIssued(userId, bookId);

        // Calculate fine: 20 rupees per day beyond 14
        int duration = returnDay - borrowDay;
        int fine = duration > 14 ? (duration - 14) * 20 : 0;

        // Waitlist promotion: dequeue head, mark copy as HELD_FOR them
        if (book.hasWaitlist()) {
            String nextUserId = book.dequeueWaitlist();
            borrowRepo.removeWaitlisted(nextUserId, bookId);
            book.holdFor(nextUserId);
        } else {
            book.incrementAvailable();
        }

        return "RETURNED," + fine;
    }

    // --------- AUDIT: users having a book ---------

    public List<String> usersHavingBook(String bookId) {
        Book book = bookRepo.get(bookId);
        if (book == null) return new ArrayList<>();
        List<String> users = new ArrayList<>(book.getIssuedUserIds());
        Collections.sort(users);
        return users;
    }

    // --------- AUDIT: books issued to a user ---------

    public List<String> booksIssuedToUser(String userId) {
        List<String> result = new ArrayList<>(borrowRepo.getIssuedBooks(userId));
        Collections.sort(result);
        return result;
    }
}
