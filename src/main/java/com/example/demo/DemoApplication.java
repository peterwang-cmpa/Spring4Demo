package com.example.demo;

import com.example.demo.config.DemoProps;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(DemoProps.class)
public class DemoApplication {
    public static void main(String[] args) {
        // Instance main style (JEP 512) - but adapted for Spring
        SpringApplication.run(DemoApplication.class, args);
    }
}
