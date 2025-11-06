package com.example.demo.service;

import org.springframework.stereotype.Service;

/**
 * Demonstrates Stable Values (JEP 502) - Preview feature
 * Stable values are immutable objects treated as JVM constants
 * Performs like final fields but with flexible initialization timing
 */
@Service
public class StableValueService {
    
    // In Java 25 with preview, this would be annotated with @StableValue
    // For now, using final static to demonstrate the concept
    // @StableValue (when available)
    private static final double GRAVITY = 9.81; // Treated as JVM constant - inlined
    private static final double PI = Math.PI;
    private static final int MAX_RETRIES = 3;
    
    // Complex stable value example (concept)
    private static final String API_BASE_URL = "https://api.example.com/v1";
    
    /**
     * Stable values are inlined by JVM for performance
     * Like final fields but with more flexible init timing
     */
    public double calculateFallDistance(double time) {
        // GRAVITY is inlined - no field access overhead
        return 0.5 * GRAVITY * time * time;
    }
    
    public double calculateCircleArea(double radius) {
        // PI is inlined
        return PI * radius * radius;
    }
    
    public String buildApiUrl(String endpoint) {
        // API_BASE_URL is inlined
        return API_BASE_URL + endpoint;
    }
    
    public int getMaxRetries() {
        return MAX_RETRIES; // Inlined constant
    }
}

