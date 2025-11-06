package com.example.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesSource;

/**
 * Spring Boot 4.0: @ConfigurationPropertiesSource
 * Better property binding in modular setups
 * Replaces/enhances @ConfigurationProperties with module-aware binding
 */
@ConfigurationProperties(prefix = "demo")
@ConfigurationPropertiesSource // Spring Boot 4.0: Scoped to modules
public class DemoProps {
    private String name = "World";
    private int port = 8080;

    // Flexible constructor (JEP 513 concept): Validation before implicit super
    // In Java 25 with JEP 513, you can validate before calling super()
    public DemoProps() {
        // JEP 513 allows validation before implicit super() call
        // Note: This is simplified - actual JEP 513 allows validating before super() in
        // constructors
        // For now, validation can be done via @Valid or in setters
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }
}
