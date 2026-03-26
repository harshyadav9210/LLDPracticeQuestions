package com.example.LLD.FlipkartLLD.LibraryManagement.repository;

import com.example.LLD.FlipkartLLD.LibraryManagement.entity.Book;

import java.util.*;

public class BookRepository {
    private final Map<String, Book> books = new HashMap<>();              // bookId → Book
    private final Map<String, String> titleAuthorToId = new HashMap<>();  // "title|author" → bookId

    public void add(Book book, String titleAuthorKey) {
        books.put(book.getBookId(), book);
        titleAuthorToId.put(titleAuthorKey, book.getBookId());
    }

    public Book get(String bookId) {
        return books.get(bookId);
    }

    public Book getByTitleAuthor(String titleAuthorKey) {
        String bookId = titleAuthorToId.get(titleAuthorKey);
        return bookId != null ? books.get(bookId) : null;
    }
}

