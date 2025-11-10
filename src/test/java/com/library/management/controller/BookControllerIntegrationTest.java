package com.library.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.management.dto.BookRequest;
import com.library.management.model.Book;
import com.library.management.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testGetAllBooks_AsUser_Success() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.data[0].title").exists())
                .andExpect(jsonPath("$.data[0].isbn").exists());
    }

    @Test
    void testGetAllBooks_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testGetBookById_Success() throws Exception {
        Book book = bookRepository.findAll().get(0);

        mockMvc.perform(get("/api/books/" + book.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(book.getId()))
                .andExpect(jsonPath("$.data.title").value(book.getTitle()))
                .andExpect(jsonPath("$.data.isbn").value(book.getIsbn()));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testGetBookById_NotFound() throws Exception {
        mockMvc.perform(get("/api/books/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testSearchBooks_Success() throws Exception {
        mockMvc.perform(get("/api/books/search")
                        .param("keyword", "Harry"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testGetAvailableBooks_Success() throws Exception {
        mockMvc.perform(get("/api/books/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", isA(java.util.List.class)));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testCreateBook_AsLibrarian_Success() throws Exception {
        BookRequest request = new BookRequest(
                "Test Book Title",
                "978-1234567890",
                "Test description",
                2024,
                "Test Publisher",
                5,
                5,
                1L,  // authorId
                1L   // categoryId
        );

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Book created successfully"))
                .andExpect(jsonPath("$.data.title").value("Test Book Title"))
                .andExpect(jsonPath("$.data.isbn").value("978-1234567890"));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testCreateBook_AsUser_Forbidden() throws Exception {
        BookRequest request = new BookRequest(
                "Test Book",
                "978-9876543210",
                "Description",
                2024,
                "Publisher",
                3,
                3,
                1L,
                1L
        );

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testUpdateBook_AsLibrarian_Success() throws Exception {
        Book book = bookRepository.findAll().get(0);

        BookRequest request = new BookRequest(
                "Updated Title",
                book.getIsbn(),
                "Updated description",
                book.getPublishedYear(),
                "Updated Publisher",
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getAuthor().getId(),
                book.getCategory().getId()
        );

        mockMvc.perform(put("/api/books/" + book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Book updated successfully"))
                .andExpect(jsonPath("$.data.title").value("Updated Title"));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testUpdateBook_AsUser_Forbidden() throws Exception {
        Book book = bookRepository.findAll().get(0);

        BookRequest request = new BookRequest(
                "Updated Title",
                book.getIsbn(),
                "Description",
                2024,
                "Publisher",
                3,
                3,
                1L,
                1L
        );

        mockMvc.perform(put("/api/books/" + book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testDeleteBook_AsAdmin_Success() throws Exception {
        // Create a book first
        BookRequest request = new BookRequest(
                "Book to Delete",
                "978-1111111111",
                "Description",
                2024,
                "Publisher",
                1,
                1,
                1L,
                1L
        );

        String response = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long bookId = objectMapper.readTree(response).get("data").get("id").asLong();

        // Now delete it
        mockMvc.perform(delete("/api/books/" + bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Book deleted successfully"));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testDeleteBook_AsLibrarian_Forbidden() throws Exception {
        Book book = bookRepository.findAll().get(0);

        mockMvc.perform(delete("/api/books/" + book.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testCreateBook_InvalidData_ValidationError() throws Exception {
        BookRequest request = new BookRequest(
                "",  // Empty title - should fail validation
                "",
                "Description",
                2024,
                "Publisher",
                3,
                3,
                1L,
                1L
        );

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}

