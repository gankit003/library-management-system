package com.library.management.service;

import com.library.management.dto.LoanRequest;
import com.library.management.model.BookLoan;
import com.library.management.model.LoanStatus;

import java.util.List;

public interface BookLoanService {
    
    BookLoan issueLoan(LoanRequest loanRequest, String librarianUsername);
    
    BookLoan returnLoan(Long loanId, String librarianUsername);
    
    BookLoan getLoanById(Long id);
    
    List<BookLoan> getAllLoans();
    
    List<BookLoan> getLoansByUser(Long userId);
    
    List<BookLoan> getLoansByBook(Long bookId);
    
    List<BookLoan> getLoansByStatus(LoanStatus status);
    
    List<BookLoan> getOverdueLoans();
    
    void updateOverdueLoans();
}

