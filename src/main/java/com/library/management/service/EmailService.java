package com.library.management.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Example 2: Email Service using @Value for external service configuration
 * This is a demo service - actual email sending is not implemented
 */
@Service
@Slf4j
public class EmailService {
    
    // ========================================
    // Example 2: @Value for Email Configuration
    // ========================================
    @Value("${email.service.enabled}")
    private boolean emailEnabled;
    
    @Value("${email.service.host}")
    private String smtpHost;
    
    @Value("${email.service.port}")
    private int smtpPort;
    
    @Value("${email.service.username}")
    private String username;
    
    @Value("${email.service.password}")
    private String password;
    
    @Value("${email.service.from}")
    private String fromEmail;
    
    /**
     * Send email notification
     * This is a demo method - doesn't actually send email
     */
    public void sendEmail(String to, String subject, String body) {
        if (!emailEnabled) {
            log.info("Email service is disabled. Skipping email to: {}", to);
            return;
        }
        
        log.info("=== Email Service Configuration ===");
        log.info("SMTP Host: {}", smtpHost);
        log.info("SMTP Port: {}", smtpPort);
        log.info("From: {}", fromEmail);
        log.info("===================================");
        
        log.info("Sending email to: {}", to);
        log.info("Subject: {}", subject);
        log.info("Body: {}", body);
        
        // In real implementation, you would use JavaMailSender here
        // For demo purposes, we just log
        log.info("✅ Email sent successfully (simulated)");
    }
    
    /**
     * Send loan confirmation email
     */
    public void sendLoanConfirmation(String userEmail, String bookTitle, String dueDate) {
        String subject = "Book Loan Confirmation";
        String body = String.format(
            "Dear User,\n\n" +
            "You have successfully borrowed: %s\n" +
            "Due Date: %s\n\n" +
            "Thank you!\n" +
            "Library Team",
            bookTitle, dueDate
        );
        
        sendEmail(userEmail, subject, body);
    }
    
    /**
     * Send overdue reminder
     */
    public void sendOverdueReminder(String userEmail, String bookTitle, int daysOverdue) {
        String subject = "Book Overdue Reminder";
        String body = String.format(
            "Dear User,\n\n" +
            "Your borrowed book '%s' is overdue by %d days.\n" +
            "Please return it as soon as possible.\n\n" +
            "Library Team",
            bookTitle, daysOverdue
        );
        
        sendEmail(userEmail, subject, body);
    }
}

