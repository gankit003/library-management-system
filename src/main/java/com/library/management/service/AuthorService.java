package com.library.management.service;

import com.library.management.model.Author;

import java.util.List;

public interface AuthorService {
    
    Author createAuthor(Author author);
    
    Author getAuthorById(Long id);
    
    List<Author> getAllAuthors();
    
    Author updateAuthor(Long id, Author author);
    
    void deleteAuthor(Long id);
    
    List<Author> searchAuthorsByName(String name);
}

