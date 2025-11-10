package com.library.management.repository;

import com.library.management.model.BookLoan;
import com.library.management.model.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookLoanRepository extends JpaRepository<BookLoan, Long> {
    
    List<BookLoan> findByUserId(Long userId);
    
    List<BookLoan> findByBookId(Long bookId);
    
    List<BookLoan> findByStatus(LoanStatus status);
    
    List<BookLoan> findByUserIdAndStatus(Long userId, LoanStatus status);
    
    List<BookLoan> findByDueDateBeforeAndStatus(LocalDateTime date, LoanStatus status);
    
    @Query("SELECT bl FROM BookLoan bl WHERE bl.status = 'ACTIVE' AND bl.dueDate < :currentDate")
    List<BookLoan> findOverdueLoans(LocalDateTime currentDate);
    
    long countByUserIdAndStatus(Long userId, LoanStatus status);
}

