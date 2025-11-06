package com.example.demo.service;

import org.springframework.stereotype.Service;

@Service
public class ComputeService {
    // Note: @StableValue (JEP 502) is a preview feature - using final constant for
    // now
    // In Java 25 with preview enabled, this would be annotated with @StableValue
    private static final double PI = Math.PI; // Treated as JVM constant (JEP 502 concept)

    public double computeCircleArea(double radius) {
        return PI * radius * radius; // Inlined performance optimization
    }
}
