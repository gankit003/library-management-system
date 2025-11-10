package com.library.management.model;

/**
 * User roles for authorization
 * ADMIN - Full access to all resources
 * LIBRARIAN - Can manage books and issue/return operations
 * USER - Read-only access
 */
public enum Role {
    ADMIN,
    LIBRARIAN,
    USER
}

