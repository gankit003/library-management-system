package com.library.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.management.dto.LoanRequest;
import com.library.management.model.Book;
import com.library.management.model.BookLoan;
import com.library.management.model.User;
import com.library.management.repository.BookLoanRepository;
import com.library.management.repository.BookRepository;
import com.library.management.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookLoanControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookLoanRepository bookLoanRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testGetAllLoans_AsUser_Forbidden() throws Exception {
        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testGetAllLoans_AsLibrarian_Success() throws Exception {
        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetAllLoans_AsAdmin_Success() throws Exception {
        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testIssueLoan_Success() throws Exception {
        User user = userRepository.findByUsername("john").orElseThrow();
        Book book = bookRepository.findByAvailableCopiesGreaterThan(0).get(0);

        LoanRequest request = new LoanRequest(
                user.getId(),
                book.getId(),
                "Test loan"
        );

        mockMvc.perform(post("/api/loans/issue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Book issued successfully"))
                .andExpect(jsonPath("$.data.user.id").value(user.getId()))
                .andExpect(jsonPath("$.data.book.id").value(book.getId()))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testIssueLoan_AsUser_Forbidden() throws Exception {
        LoanRequest request = new LoanRequest(3L, 1L, "Test");

        mockMvc.perform(post("/api/loans/issue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testReturnLoan_Success() throws Exception {
        // First issue a loan
        User user = userRepository.findByUsername("john").orElseThrow();
        Book book = bookRepository.findByAvailableCopiesGreaterThan(0).get(0);

        LoanRequest issueRequest = new LoanRequest(user.getId(), book.getId(), "Test loan");

        String issueResponse = mockMvc.perform(post("/api/loans/issue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(issueRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long loanId = objectMapper.readTree(issueResponse).get("data").get("id").asLong();

        // Now return the loan
        mockMvc.perform(post("/api/loans/return/" + loanId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Book returned successfully"))
                .andExpect(jsonPath("$.data.status").value("RETURNED"))
                .andExpect(jsonPath("$.data.returnDate").exists());
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testGetLoansByUser_Success() throws Exception {
        User user = userRepository.findByUsername("john").orElseThrow();

        mockMvc.perform(get("/api/loans/user/" + user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testGetLoansByBook_Success() throws Exception {
        Book book = bookRepository.findAll().get(0);

        mockMvc.perform(get("/api/loans/book/" + book.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testGetLoansByStatus_Success() throws Exception {
        mockMvc.perform(get("/api/loans/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testGetOverdueLoans_Success() throws Exception {
        mockMvc.perform(get("/api/loans/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testUpdateOverdueLoans_Success() throws Exception {
        mockMvc.perform(post("/api/loans/update-overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Overdue loans updated"));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testIssueLoan_BookNotAvailable() throws Exception {
        // Find a book and issue all copies
        Book book = bookRepository.findByAvailableCopiesGreaterThan(0).get(0);
        User user = userRepository.findByUsername("john").orElseThrow();
        
        // Issue until no copies available
        int copiesToIssue = book.getAvailableCopies();
        for (int i = 0; i < copiesToIssue; i++) {
            LoanRequest request = new LoanRequest(user.getId(), book.getId(), "Test");
            mockMvc.perform(post("/api/loans/issue")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // Try to issue one more - should fail
        LoanRequest request = new LoanRequest(user.getId(), book.getId(), "Test");
        mockMvc.perform(post("/api/loans/issue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Book is not available for loan"));
    }
}

