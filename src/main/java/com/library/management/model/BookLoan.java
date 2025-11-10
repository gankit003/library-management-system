package com.library.management.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "book_loans")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookLoan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private User user;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_id", nullable = false)
    @NotNull(message = "Book is required")
    private Book book;
    
    @Column(name = "loan_date", nullable = false)
    @NotNull(message = "Loan date is required")
    private LocalDateTime loanDate;
    
    @Column(name = "due_date", nullable = false)
    @NotNull(message = "Due date is required")
    private LocalDateTime dueDate;
    
    @Column(name = "return_date")
    private LocalDateTime returnDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status = LoanStatus.ACTIVE;
    
    @DecimalMin(value = "0.0", message = "Fine amount must be at least 0")
    @Column(name = "fine_amount", precision = 8, scale = 2)
    private BigDecimal fineAmount = BigDecimal.ZERO;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @Column(length = 255)
    private String notes;
    
    @CreationTimestamp
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;
    
    // Check if loan is overdue
    public boolean isOverdue() {
        return status == LoanStatus.ACTIVE && 
               LocalDateTime.now().isAfter(dueDate);
    }
    
    // Calculate fine for overdue books (e.g., $1 per day)
    public BigDecimal calculateFine() {
        if (isOverdue()) {
            long daysOverdue = java.time.Duration.between(dueDate, LocalDateTime.now()).toDays();
            return BigDecimal.valueOf(daysOverdue).multiply(BigDecimal.ONE);
        }
        return BigDecimal.ZERO;
    }
}

