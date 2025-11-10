package com.library.management.controller;

import com.library.management.dto.ApiResponse;
import com.library.management.dto.LoanRequest;
import com.library.management.model.BookLoan;
import com.library.management.model.LoanStatus;
import com.library.management.service.BookLoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
public class BookLoanController {
    
    private final BookLoanService bookLoanService;
    
    @GetMapping
    public ResponseEntity<ApiResponse> getAllLoans() {
        List<BookLoan> loans = bookLoanService.getAllLoans();
        return ResponseEntity.ok(ApiResponse.success("Loans retrieved successfully", loans));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getLoanById(@PathVariable Long id) {
        BookLoan loan = bookLoanService.getLoanById(id);
        return ResponseEntity.ok(ApiResponse.success("Loan retrieved successfully", loan));
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> getLoansByUser(@PathVariable Long userId) {
        List<BookLoan> loans = bookLoanService.getLoansByUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User loans retrieved", loans));
    }
    
    @GetMapping("/book/{bookId}")
    public ResponseEntity<ApiResponse> getLoansByBook(@PathVariable Long bookId) {
        List<BookLoan> loans = bookLoanService.getLoansByBook(bookId);
        return ResponseEntity.ok(ApiResponse.success("Book loans retrieved", loans));
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse> getLoansByStatus(@PathVariable String status) {
        LoanStatus loanStatus = LoanStatus.valueOf(status.toUpperCase());
        List<BookLoan> loans = bookLoanService.getLoansByStatus(loanStatus);
        return ResponseEntity.ok(ApiResponse.success("Loans by status retrieved", loans));
    }
    
    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse> getOverdueLoans() {
        List<BookLoan> loans = bookLoanService.getOverdueLoans();
        return ResponseEntity.ok(ApiResponse.success("Overdue loans retrieved", loans));
    }
    
    @PostMapping("/issue")
    public ResponseEntity<ApiResponse> issueLoan(
            @Valid @RequestBody LoanRequest loanRequest,
            Authentication authentication) {
        String librarianUsername = authentication.getName();
        BookLoan loan = bookLoanService.issueLoan(loanRequest, librarianUsername);
        return new ResponseEntity<>(
                ApiResponse.success("Book issued successfully", loan),
                HttpStatus.CREATED
        );
    }
    
    @PostMapping("/return/{loanId}")
    public ResponseEntity<ApiResponse> returnLoan(
            @PathVariable Long loanId,
            Authentication authentication) {
        String librarianUsername = authentication.getName();
        BookLoan loan = bookLoanService.returnLoan(loanId, librarianUsername);
        return ResponseEntity.ok(ApiResponse.success("Book returned successfully", loan));
    }
    
    @PostMapping("/update-overdue")
    public ResponseEntity<ApiResponse> updateOverdueLoans() {
        bookLoanService.updateOverdueLoans();
        return ResponseEntity.ok(ApiResponse.success("Overdue loans updated"));
    }
}

