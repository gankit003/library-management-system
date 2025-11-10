package com.library.management.service;

import com.library.management.dto.LoanRequest;
import com.library.management.exception.BadRequestException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.model.Book;
import com.library.management.model.BookLoan;
import com.library.management.model.LoanStatus;
import com.library.management.model.User;
import com.library.management.repository.BookLoanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BookLoanServiceImpl implements BookLoanService {
    
    private final BookLoanRepository bookLoanRepository;
    private final BookService bookService;
    private final UserService userService;
    private final NotificationService notificationService;
    
    // ========================================
    // Example 1: @Value for Business Rules
    // ========================================
    @Value("${library.name}")
    private String libraryName;
    
    @Value("${library.max-books-per-user}")
    private int maxBooksPerUser;
    
    @Value("${library.loan-duration-days}")
    private int loanDurationDays;
    
    @Value("${library.late-fee-per-day}")
    private double lateFeePerDay;
    
    @Override
    public BookLoan issueLoan(LoanRequest loanRequest, String librarianUsername) {
        log.info("Issuing loan - Library: {}, Max books: {}, Loan duration: {} days", 
            libraryName, maxBooksPerUser, loanDurationDays);
        
        // Get user and book
        User user = userService.getUserById(loanRequest.getUserId());
        Book book = bookService.getBookById(loanRequest.getBookId());
        User librarian = userService.getUserByUsername(librarianUsername);
        
        // Check if book is available
        if (!book.isAvailable()) {
            throw new BadRequestException("Book is not available for loan");
        }
        
        // ⭐ NEW: Check if user already has an active loan for this book (using @Value)
        long activeLoansCount = bookLoanRepository.countByUserIdAndStatus(
                user.getId(), LoanStatus.ACTIVE);
        
        if (activeLoansCount >= maxBooksPerUser) {
            throw new BadRequestException("User has reached maximum loan limit (" + maxBooksPerUser + " books)");
        }
        
        // Create loan
        BookLoan loan = new BookLoan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setLoanDate(LocalDateTime.now());
        loan.setDueDate(LocalDateTime.now().plusDays(loanDurationDays));  // ⭐ Using @Value!
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setCreatedBy(librarian);
        loan.setNotes(loanRequest.getNotes());
        
        // Decrease available copies
        bookService.issueBook(book.getId());
        
        BookLoan savedLoan = bookLoanRepository.save(loan);
        
        // ⭐ Send notifications (feature flags control what gets sent)
        notificationService.notifyBookIssued(savedLoan);
        
        log.info("✅ Loan issued successfully for {} days", loanDurationDays);
        
        return savedLoan;
    }
    
    @Override
    public BookLoan returnLoan(Long loanId, String librarianUsername) {
        BookLoan loan = getLoanById(loanId);
        
        if (loan.getStatus() != LoanStatus.ACTIVE && loan.getStatus() != LoanStatus.OVERDUE) {
            throw new BadRequestException("This loan is already returned");
        }
        
        // Update loan
        loan.setReturnDate(LocalDateTime.now());
        loan.setStatus(LoanStatus.RETURNED);
        
        // Calculate fine if overdue
        if (loan.isOverdue()) {
            loan.setFineAmount(loan.calculateFine());
        }
        
        // Increase available copies
        bookService.returnBook(loan.getBook().getId());
        
        return bookLoanRepository.save(loan);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BookLoan getLoanById(Long id) {
        return bookLoanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BookLoan", "id", id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookLoan> getAllLoans() {
        return bookLoanRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookLoan> getLoansByUser(Long userId) {
        return bookLoanRepository.findByUserId(userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookLoan> getLoansByBook(Long bookId) {
        return bookLoanRepository.findByBookId(bookId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookLoan> getLoansByStatus(LoanStatus status) {
        return bookLoanRepository.findByStatus(status);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookLoan> getOverdueLoans() {
        return bookLoanRepository.findOverdueLoans(LocalDateTime.now());
    }
    
    @Override
    public void updateOverdueLoans() {
        List<BookLoan> overdueLoans = getOverdueLoans();
        for (BookLoan loan : overdueLoans) {
            if (loan.getStatus() == LoanStatus.ACTIVE) {
                loan.setStatus(LoanStatus.OVERDUE);
                loan.setFineAmount(loan.calculateFine());
                bookLoanRepository.save(loan);
            }
        }
    }
}

