package com.library.management.service;

import com.library.management.model.BookLoan;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * Example 3: Notification Service using @Value for feature flags
 * Demonstrates how to enable/disable features using configuration
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final EmailService emailService;
    
    // ========================================
    // Example 3: @Value for Feature Flags
    // ========================================
    @Value("${feature.email-notifications}")
    private boolean emailNotificationsEnabled;
    
    @Value("${feature.sms-notifications}")
    private boolean smsNotificationsEnabled;
    
    @Value("${feature.overdue-reminders}")
    private boolean overdueRemindersEnabled;
    
    @Value("${feature.book-recommendations}")
    private boolean bookRecommendationsEnabled;
    
    /**
     * Send notifications when book is issued
     */
    public void notifyBookIssued(BookLoan loan) {
        log.info("=== Feature Flags Status ===");
        log.info("Email Notifications: {}", emailNotificationsEnabled ? "ENABLED" : "DISABLED");
        log.info("SMS Notifications: {}", smsNotificationsEnabled ? "ENABLED" : "DISABLED");
        log.info("===========================");
        
        String bookTitle = loan.getBook().getTitle();
        String userEmail = loan.getUser().getEmail();
        String dueDate = loan.getDueDate().format(DateTimeFormatter.ISO_DATE);
        
        // Email notification (if enabled)
        if (emailNotificationsEnabled) {
            log.info("✅ Email notification is ENABLED - Sending email...");
            emailService.sendLoanConfirmation(userEmail, bookTitle, dueDate);
        } else {
            log.info("⏭️ Email notification is DISABLED - Skipping email");
        }
        
        // SMS notification (if enabled)
        if (smsNotificationsEnabled) {
            log.info("✅ SMS notification is ENABLED - Sending SMS...");
            sendSMS(loan.getUser().getUsername(), "Book issued: " + bookTitle);
        } else {
            log.info("⏭️ SMS notification is DISABLED - Skipping SMS");
        }
    }
    
    /**
     * Send overdue reminders
     */
    public void sendOverdueReminder(BookLoan loan, int daysOverdue) {
        if (!overdueRemindersEnabled) {
            log.info("⏭️ Overdue reminders are DISABLED - Skipping reminder");
            return;
        }
        
        log.info("✅ Overdue reminders are ENABLED - Sending reminders...");
        
        String bookTitle = loan.getBook().getTitle();
        String userEmail = loan.getUser().getEmail();
        
        if (emailNotificationsEnabled) {
            emailService.sendOverdueReminder(userEmail, bookTitle, daysOverdue);
        }
        
        if (smsNotificationsEnabled) {
            String message = String.format("Book '%s' is %d days overdue. Please return!", 
                bookTitle, daysOverdue);
            sendSMS(loan.getUser().getUsername(), message);
        }
    }
    
    /**
     * Send book recommendations (if feature is enabled)
     */
    public void sendRecommendations(String userEmail) {
        if (!bookRecommendationsEnabled) {
            log.info("⏭️ Book recommendations feature is DISABLED");
            return;
        }
        
        log.info("✅ Book recommendations feature is ENABLED");
        
        if (emailNotificationsEnabled) {
            String subject = "Book Recommendations for You";
            String body = "Based on your reading history, we recommend:\n" +
                         "1. Clean Code by Robert Martin\n" +
                         "2. Design Patterns by Gang of Four\n";
            
            emailService.sendEmail(userEmail, subject, body);
        }
    }
    
    /**
     * Demo method for SMS (doesn't actually send SMS)
     */
    private void sendSMS(String phoneNumber, String message) {
        log.info("📱 Sending SMS to: {}", phoneNumber);
        log.info("📱 Message: {}", message);
        log.info("✅ SMS sent successfully (simulated)");
    }
    
    /**
     * Display all feature flags status
     */
    public void displayFeatureFlags() {
        log.info("=== Feature Flags Configuration ===");
        log.info("Email Notifications: {}", emailNotificationsEnabled);
        log.info("SMS Notifications: {}", smsNotificationsEnabled);
        log.info("Overdue Reminders: {}", overdueRemindersEnabled);
        log.info("Book Recommendations: {}", bookRecommendationsEnabled);
        log.info("===================================");
    }
}

