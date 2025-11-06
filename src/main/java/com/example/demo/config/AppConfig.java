package com.example.demo.config;

import org.springframework.boot.context.properties.ConfigurationPropertiesSource;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot 4.0: @ConfigurationPropertiesSource
 * Better property binding in modular setups
 * Scoped to modules for cleaner configuration
 */
@Configuration
@ConfigurationPropertiesSource
public class AppConfig {
    // In Spring Boot 4.0, @ConfigurationPropertiesSource provides
    // better property binding and validation
    // Works seamlessly with Java modules (JEP 511)
}

