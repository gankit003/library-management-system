package com.library.management.controller;

import com.library.management.dto.ApiResponse;
import com.library.management.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller to view application configuration values
 * Demonstrates @Value usage in action
 */
@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")  // Only admins can view config
public class ConfigController {
    
    private final NotificationService notificationService;
    
    // Inject configuration values to display
    @Value("${library.name}")
    private String libraryName;
    
    @Value("${library.max-books-per-user}")
    private int maxBooksPerUser;
    
    @Value("${library.loan-duration-days}")
    private int loanDurationDays;
    
    @Value("${library.late-fee-per-day}")
    private double lateFeePerDay;
    
    @Value("${library.allow-renewals}")
    private boolean allowRenewals;
    
    @Value("${email.service.enabled}")
    private boolean emailEnabled;
    
    @Value("${email.service.host}")
    private String smtpHost;
    
    @Value("${feature.email-notifications}")
    private boolean emailNotificationsEnabled;
    
    @Value("${feature.sms-notifications}")
    private boolean smsNotificationsEnabled;
    
    @Value("${feature.overdue-reminders}")
    private boolean overdueRemindersEnabled;
    
    @Value("${feature.book-recommendations}")
    private boolean bookRecommendationsEnabled;
    
    /**
     * Get all configuration values
     * GET /api/config
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getConfiguration() {
        
        Map<String, Object> config = new HashMap<>();
        
        // Business Rules
        Map<String, Object> businessRules = new HashMap<>();
        businessRules.put("libraryName", libraryName);
        businessRules.put("maxBooksPerUser", maxBooksPerUser);
        businessRules.put("loanDurationDays", loanDurationDays);
        businessRules.put("lateFeePerDay", lateFeePerDay);
        businessRules.put("allowRenewals", allowRenewals);
        
        // Email Configuration
        Map<String, Object> emailConfig = new HashMap<>();
        emailConfig.put("enabled", emailEnabled);
        emailConfig.put("smtpHost", smtpHost);
        // Don't expose sensitive data like password
        
        // Feature Flags
        Map<String, Object> featureFlags = new HashMap<>();
        featureFlags.put("emailNotifications", emailNotificationsEnabled);
        featureFlags.put("smsNotifications", smsNotificationsEnabled);
        featureFlags.put("overdueReminders", overdueRemindersEnabled);
        featureFlags.put("bookRecommendations", bookRecommendationsEnabled);
        
        config.put("businessRules", businessRules);
        config.put("emailService", emailConfig);
        config.put("featureFlags", featureFlags);
        
        return ResponseEntity.ok(
            ApiResponse.success("Configuration retrieved successfully", config)
        );
    }
    
    /**
     * Get business rules only
     * GET /api/config/business-rules
     */
    @GetMapping("/business-rules")
    public ResponseEntity<ApiResponse> getBusinessRules() {
        Map<String, Object> businessRules = new HashMap<>();
        businessRules.put("libraryName", libraryName);
        businessRules.put("maxBooksPerUser", maxBooksPerUser);
        businessRules.put("loanDurationDays", loanDurationDays);
        businessRules.put("lateFeePerDay", lateFeePerDay);
        businessRules.put("allowRenewals", allowRenewals);
        
        return ResponseEntity.ok(
            ApiResponse.success("Business rules retrieved", businessRules)
        );
    }
    
    /**
     * Get feature flags status
     * GET /api/config/feature-flags
     */
    @GetMapping("/feature-flags")
    public ResponseEntity<ApiResponse> getFeatureFlags() {
        Map<String, Object> featureFlags = new HashMap<>();
        featureFlags.put("emailNotifications", emailNotificationsEnabled);
        featureFlags.put("smsNotifications", smsNotificationsEnabled);
        featureFlags.put("overdueReminders", overdueRemindersEnabled);
        featureFlags.put("bookRecommendations", bookRecommendationsEnabled);
        
        return ResponseEntity.ok(
            ApiResponse.success("Feature flags retrieved", featureFlags)
        );
    }
}

