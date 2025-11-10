package com.library.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.management.model.Author;
import com.library.management.repository.AuthorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthorControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthorRepository authorRepository;

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testGetAllAuthors_AsUser_Success() throws Exception {
        mockMvc.perform(get("/api/authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))));
    }

    @Test
    void testGetAllAuthors_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/authors"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testGetAuthorById_Success() throws Exception {
        Author author = authorRepository.findAll().get(0);

        mockMvc.perform(get("/api/authors/" + author.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(author.getId()))
                .andExpect(jsonPath("$.data.name").value(author.getName()));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testSearchAuthors_Success() throws Exception {
        mockMvc.perform(get("/api/authors/search")
                        .param("name", "Rowling"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testCreateAuthor_AsLibrarian_Success() throws Exception {
        Author author = new Author();
        author.setName("Test Author");
        author.setBio("Test biography");
        author.setBirthDate(LocalDate.of(1980, 1, 1));
        author.setNationality("American");

        mockMvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(author)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Author created successfully"))
                .andExpect(jsonPath("$.data.name").value("Test Author"));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testCreateAuthor_AsUser_Forbidden() throws Exception {
        Author author = new Author();
        author.setName("Test Author");

        mockMvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(author)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testUpdateAuthor_AsLibrarian_Success() throws Exception {
        Author author = authorRepository.findAll().get(0);
        author.setBio("Updated biography");

        mockMvc.perform(put("/api/authors/" + author.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(author)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Author updated successfully"));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void testUpdateAuthor_AsUser_Forbidden() throws Exception {
        Author author = authorRepository.findAll().get(0);

        mockMvc.perform(put("/api/authors/" + author.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(author)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testDeleteAuthor_AsAdmin_Success() throws Exception {
        // Create a test author to delete
        Author author = new Author();
        author.setName("Author to Delete");
        author.setBio("Test");
        author = authorRepository.save(author);

        mockMvc.perform(delete("/api/authors/" + author.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Author deleted successfully"));
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void testDeleteAuthor_AsLibrarian_Forbidden() throws Exception {
        Author author = authorRepository.findAll().get(0);

        mockMvc.perform(delete("/api/authors/" + author.getId()))
                .andExpect(status().isForbidden());
    }
}

