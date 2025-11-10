package com.library.management.service;

import com.library.management.model.Role;
import com.library.management.model.User;

import java.util.List;

public interface UserService {
    
    User createUser(User user);
    
    User getUserById(Long id);
    
    User getUserByUsername(String username);
    
    List<User> getAllUsers();
    
    User updateUser(Long id, User user);
    
    void deleteUser(Long id);
    
    User updateUserRole(Long id, Role role);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    List<User> getUsersByRole(Role role);
}

