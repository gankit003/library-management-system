package com.library.management.service;

import com.library.management.dto.BookRequest;
import com.library.management.model.Book;

import java.util.List;

public interface BookService {
    
    Book createBook(BookRequest bookRequest);
    
    Book getBookById(Long id);
    
    List<Book> getAllBooks();
    
    Book updateBook(Long id, BookRequest bookRequest);
    
    void deleteBook(Long id);
    
    List<Book> searchBooks(String keyword);
    
    List<Book> getBooksByAuthor(Long authorId);
    
    List<Book> getBooksByCategory(Long categoryId);
    
    List<Book> getAvailableBooks();
    
    Book issueBook(Long bookId);
    
    Book returnBook(Long bookId);
}

