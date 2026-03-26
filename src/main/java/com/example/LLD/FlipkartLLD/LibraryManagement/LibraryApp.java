package com.example.LLD.FlipkartLLD.LibraryManagement;

import com.example.LLD.FlipkartLLD.LibraryManagement.repository.*;
import com.example.LLD.FlipkartLLD.LibraryManagement.service.*;

public class LibraryApp {
    public static void main(String[] args) {
        // Wire layers
        BookRepository bookRepo = new BookRepository();
        UserRepository userRepo = new UserRepository();
        BorrowRepository borrowRepo = new BorrowRepository();
        BookService bookService = new BookService(bookRepo);
        UserService userService = new UserService(userRepo);
        LibraryService libraryService = new LibraryService(bookRepo, userService, borrowRepo);

        // === Example 1: Add books, register users, issue immediately ===
        System.out.println("=== Example 1 ===");
        System.out.println(bookService.addBook("Harry Potter and the Sorcerer's Stone", "J K Rowling", 2));
        // BOOK_ID,ROW1000
        System.out.println(bookService.addBook("Harry Potter and the Sorcerer's Stone", "J K Rowling", 1));
        // BOOK_ID,ROW1000 (same book, copies increase)
        System.out.println(userService.registerUser("U1", "Alice"));   // SUCCESS
        System.out.println(userService.registerUser("U2", "Bob"));     // SUCCESS

        System.out.println(libraryService.requestBorrow("U1", "ROW1000", 1));  // ISSUED
        System.out.println(libraryService.requestBorrow("U2", "ROW1000", 1));  // ISSUED

        System.out.println("usersHavingBook: " + libraryService.usersHavingBook("ROW1000"));       // [U1, U2]
        System.out.println("booksIssuedToUser: " + libraryService.booksIssuedToUser("U1"));        // [ROW1000]

        // === Example 2: Waitlist, HELD_FOR, fine on return ===
        System.out.println("\n=== Example 2 ===");
        // Fresh data — reuse same system, new users + book
        System.out.println(userService.registerUser("U3", "Charlie"));  // SUCCESS
        System.out.println(bookService.addBook("Clean Code", "Robert C Martin", 1));  // BOOK_ID,MAR1000

        System.out.println(libraryService.requestBorrow("U1", "MAR1000", 5));   // ISSUED
        System.out.println(libraryService.requestBorrow("U2", "MAR1000", 6));   // WAITLISTED,1
        System.out.println(libraryService.requestBorrow("U3", "MAR1000", 6));   // WAITLISTED,2

        System.out.println(libraryService.returnBook("U1", "MAR1000", 10));     // RETURNED,0 (held for U2)

        System.out.println(libraryService.requestBorrow("U3", "MAR1000", 10));  // ALREADY_WAITLISTED
        System.out.println(libraryService.requestBorrow("U2", "MAR1000", 10));  // ISSUED (held copy)

        System.out.println(libraryService.returnBook("U2", "MAR1000", 30));     // RETURNED,120 (held for U3)
        System.out.println(libraryService.requestBorrow("U3", "MAR1000", 30));  // ISSUED

        System.out.println("usersHavingBook: " + libraryService.usersHavingBook("MAR1000"));  // [U3]
        System.out.println("booksIssuedToUser U2: " + libraryService.booksIssuedToUser("U2")); // []

        // === Example 3: Fine calculation ===
        System.out.println("\n=== Example 3 ===");
        System.out.println(bookService.addBook("The Hobbit", "J R R Tolkien", 1));  // BOOK_ID,TOL1000
        System.out.println(libraryService.requestBorrow("U1", "TOL1000", 1));       // ISSUED
        System.out.println(libraryService.returnBook("U1", "TOL1000", 20));         // RETURNED,100 (19-14=5, 5*20=100)
        System.out.println("usersHavingBook: " + libraryService.usersHavingBook("TOL1000"));  // []
        System.out.println("booksIssuedToUser U1: " + libraryService.booksIssuedToUser("U1")); // [ROW1000] (still has HP)

        // === Edge cases ===
        System.out.println("\n=== Edge Cases ===");
        System.out.println("duplicate user:  " + userService.registerUser("U1", "Alice"));        // USER_ALREADY_EXISTS
        System.out.println("invalid input:   " + bookService.addBook("", "Author", 1));           // INVALID_INPUT
        System.out.println("invalid copies:  " + bookService.addBook("X", "Y", 0));               // INVALID_COPIES
        System.out.println("user not found:  " + libraryService.requestBorrow("GHOST", "ROW1000", 1));  // USER_NOT_FOUND
        System.out.println("book not found:  " + libraryService.requestBorrow("U1", "XXX", 1));         // BOOK_NOT_FOUND
        System.out.println("already issued:  " + libraryService.requestBorrow("U1", "ROW1000", 5));     // ALREADY_ISSUED_TO_USER
        System.out.println("not issued:      " + libraryService.returnBook("U2", "TOL1000", 10));       // NOT_ISSUED_TO_USER

        // Unregister checks
        System.out.println("has books:       " + libraryService.unregisterUser("U1"));  // USER_HAS_ISSUED_BOOKS
        System.out.println("user not found:  " + libraryService.unregisterUser("GHOST")); // USER_NOT_FOUND
    }
}

