package com.library.management.service;

import com.library.management.dto.BookRequest;
import com.library.management.exception.BadRequestException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.model.Author;
import com.library.management.model.Book;
import com.library.management.model.Category;
import com.library.management.repository.AuthorRepository;
import com.library.management.repository.BookRepository;
import com.library.management.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookServiceImpl implements BookService {
    
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    
    @Override
    public Book createBook(BookRequest bookRequest) {
        // Check if ISBN already exists
        if (bookRepository.existsByIsbn(bookRequest.getIsbn())) {
            throw new BadRequestException("Book with ISBN " + bookRequest.getIsbn() + " already exists");
        }
        
        // Validate available copies <= total copies
        if (bookRequest.getAvailableCopies() > bookRequest.getTotalCopies()) {
            throw new BadRequestException("Available copies cannot exceed total copies");
        }
        
        // Get author and category
        Author author = authorRepository.findById(bookRequest.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", bookRequest.getAuthorId()));
        
        Category category = categoryRepository.findById(bookRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", bookRequest.getCategoryId()));
        
        // Create book
        Book book = new Book();
        book.setTitle(bookRequest.getTitle());
        book.setIsbn(bookRequest.getIsbn());
        book.setDescription(bookRequest.getDescription());
        book.setPublishedYear(bookRequest.getPublishedYear());
        book.setPublisher(bookRequest.getPublisher());
        book.setTotalCopies(bookRequest.getTotalCopies());
        book.setAvailableCopies(bookRequest.getAvailableCopies());
        book.setAuthor(author);
        book.setCategory(category);
        
        return bookRepository.save(book);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    
    @Override
    public Book updateBook(Long id, BookRequest bookRequest) {
        Book book = getBookById(id);
        
        // Check if ISBN is being changed and if it's already taken
        if (!book.getIsbn().equals(bookRequest.getIsbn()) && 
            bookRepository.existsByIsbn(bookRequest.getIsbn())) {
            throw new BadRequestException("Book with ISBN " + bookRequest.getIsbn() + " already exists");
        }
        
        // Validate available copies <= total copies
        if (bookRequest.getAvailableCopies() > bookRequest.getTotalCopies()) {
            throw new BadRequestException("Available copies cannot exceed total copies");
        }
        
        // Get author and category
        Author author = authorRepository.findById(bookRequest.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", bookRequest.getAuthorId()));
        
        Category category = categoryRepository.findById(bookRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", bookRequest.getCategoryId()));
        
        // Update book
        book.setTitle(bookRequest.getTitle());
        book.setIsbn(bookRequest.getIsbn());
        book.setDescription(bookRequest.getDescription());
        book.setPublishedYear(bookRequest.getPublishedYear());
        book.setPublisher(bookRequest.getPublisher());
        book.setTotalCopies(bookRequest.getTotalCopies());
        book.setAvailableCopies(bookRequest.getAvailableCopies());
        book.setAuthor(author);
        book.setCategory(category);
        
        return bookRepository.save(book);
    }
    
    @Override
    public void deleteBook(Long id) {
        Book book = getBookById(id);
        bookRepository.delete(book);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Book> searchBooks(String keyword) {
        return bookRepository.searchBooks(keyword);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooksByAuthor(Long authorId) {
        return bookRepository.findByAuthorId(authorId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooksByCategory(Long categoryId) {
        return bookRepository.findByCategoryId(categoryId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Book> getAvailableBooks() {
        return bookRepository.findByAvailableCopiesGreaterThan(0);
    }
    
    @Override
    public Book issueBook(Long bookId) {
        Book book = getBookById(bookId);
        
        if (!book.isAvailable()) {
            throw new BadRequestException("Book is not available for loan");
        }
        
        book.decreaseAvailableCopies();
        return bookRepository.save(book);
    }
    
    @Override
    public Book returnBook(Long bookId) {
        Book book = getBookById(bookId);
        book.increaseAvailableCopies();
        return bookRepository.save(book);
    }
}

