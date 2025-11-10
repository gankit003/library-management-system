package com.library.management.model;

/**
 * Status of book loan
 */
public enum LoanStatus {
    ACTIVE,      // Book is currently borrowed
    RETURNED,    // Book has been returned
    OVERDUE      // Book return is overdue
}

