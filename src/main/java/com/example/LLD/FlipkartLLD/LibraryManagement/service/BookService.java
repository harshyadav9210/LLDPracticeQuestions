package com.example.LLD.FlipkartLLD.LibraryManagement.service;

import com.example.LLD.FlipkartLLD.LibraryManagement.entity.Book;
import com.example.LLD.FlipkartLLD.LibraryManagement.repository.BookRepository;

import java.util.HashMap;
import java.util.Map;

public class BookService {
    private final BookRepository bookRepo;
    private final Map<String, Integer> prefixCounters = new HashMap<>();   // prefix → next number

    public BookService(BookRepository bookRepo) {
        this.bookRepo = bookRepo;
    }

    public String addBook(String title, String author, int copies) {
        if (title == null || title.isEmpty() || author == null || author.isEmpty()) return "INVALID_INPUT";
        if (copies <= 0) return "INVALID_COPIES";

        String key = title + "|" + author;
        Book existing = bookRepo.getByTitleAuthor(key);

        if (existing != null) {
            existing.addCopies(copies);
            return "BOOK_ID," + existing.getBookId();
        }

        String bookId = generateBookId(author);
        Book book = new Book(bookId, title, author, copies);
        bookRepo.add(book, key);
        return "BOOK_ID," + bookId;
    }

    /**
     * ID = first 3 chars of author's last name (uppercased) + 4-digit counter starting at 1000.
     * e.g. "J K Rowling" → ROW1000, ROW1001, ...
     */
    private String generateBookId(String author) {
        String[] tokens = author.trim().split("\\s+");
        String lastName = tokens[tokens.length - 1];
        String prefix = lastName.substring(0, Math.min(3, lastName.length())).toUpperCase();

        int number = prefixCounters.getOrDefault(prefix, 1000);
        prefixCounters.put(prefix, number + 1);
        return prefix + number;
    }
}

