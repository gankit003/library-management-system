package com.library.management.service;

import com.library.management.dto.BookRequest;
import com.library.management.exception.BadRequestException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.model.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class BookServiceIntegrationTest {

    @Autowired
    private BookService bookService;

    @Test
    void testGetAllBooks() {
        List<Book> books = bookService.getAllBooks();
        assertThat(books).isNotEmpty();
        assertThat(books.size()).isGreaterThan(0);
    }

    @Test
    void testGetBookById_Success() {
        List<Book> books = bookService.getAllBooks();
        Book book = books.get(0);

        Book foundBook = bookService.getBookById(book.getId());
        assertThat(foundBook).isNotNull();
        assertThat(foundBook.getId()).isEqualTo(book.getId());
        assertThat(foundBook.getTitle()).isEqualTo(book.getTitle());
    }

    @Test
    void testGetBookById_NotFound() {
        assertThatThrownBy(() -> bookService.getBookById(9999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Book not found");
    }

    @Test
    void testSearchBooks() {
        List<Book> books = bookService.searchBooks("Harry");
        assertThat(books).isNotEmpty();
    }

    @Test
    void testGetAvailableBooks() {
        List<Book> books = bookService.getAvailableBooks();
        assertThat(books).isNotEmpty();
        books.forEach(book -> assertThat(book.getAvailableCopies()).isGreaterThan(0));
    }

    @Test
    void testCreateBook_Success() {
        BookRequest request = new BookRequest(
                "Integration Test Book",
                "978-9999999999",
                "Test description",
                2024,
                "Test Publisher",
                3,
                3,
                1L,
                1L
        );

        Book createdBook = bookService.createBook(request);
        assertThat(createdBook).isNotNull();
        assertThat(createdBook.getId()).isNotNull();
        assertThat(createdBook.getTitle()).isEqualTo("Integration Test Book");
        assertThat(createdBook.getIsbn()).isEqualTo("978-9999999999");
    }

    @Test
    void testCreateBook_DuplicateISBN() {
        List<Book> books = bookService.getAllBooks();
        String existingIsbn = books.get(0).getIsbn();

        BookRequest request = new BookRequest(
                "Test Book",
                existingIsbn,  // Duplicate ISBN
                "Description",
                2024,
                "Publisher",
                1,
                1,
                1L,
                1L
        );

        assertThatThrownBy(() -> bookService.createBook(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void testUpdateBook_Success() {
        // Create a book first
        BookRequest createRequest = new BookRequest(
                "Book to Update",
                "978-8888888888",
                "Original description",
                2024,
                "Original Publisher",
                2,
                2,
                1L,
                1L
        );
        Book createdBook = bookService.createBook(createRequest);

        // Update it
        BookRequest updateRequest = new BookRequest(
                "Updated Title",
                "978-8888888888",
                "Updated description",
                2024,
                "Updated Publisher",
                3,
                3,
                1L,
                1L
        );

        Book updatedBook = bookService.updateBook(createdBook.getId(), updateRequest);
        assertThat(updatedBook.getTitle()).isEqualTo("Updated Title");
        assertThat(updatedBook.getPublisher()).isEqualTo("Updated Publisher");
    }

    @Test
    void testIssueAndReturnBook() {
        List<Book> books = bookService.getAvailableBooks();
        Book book = books.get(0);
        int initialAvailable = book.getAvailableCopies();

        // Issue book
        Book issuedBook = bookService.issueBook(book.getId());
        assertThat(issuedBook.getAvailableCopies()).isEqualTo(initialAvailable - 1);

        // Return book
        Book returnedBook = bookService.returnBook(book.getId());
        assertThat(returnedBook.getAvailableCopies()).isEqualTo(initialAvailable);
    }
}

