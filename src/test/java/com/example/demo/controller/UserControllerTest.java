package com.example.demo.controller;

import com.example.demo.DemoApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Spring Boot 4.0: Enhanced Testing Support
 * Using WebTestClient for reactive REST API testing
 * 
 * Note: RestTestClient may be available in Spring Boot 4.0 GA.
 * WebTestClient provides excellent testing capabilities for reactive endpoints.
 */
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = DemoApplication.class)
class UserControllerTest {

    @Autowired
    private WebTestClient webClient;

    @Test
    void testPatterns() {
        webClient.get()
                .uri("/patterns?input=42")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> body.contains("Positive int"));
    }

    @Test
    void testConcurrency() {
        webClient.get()
                .uri("/concurrency")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> body.contains("Areas"));
    }

    @Test
    void testVector() {
        webClient.get()
                .uri("/vector")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> body.contains("Vector computation"));
    }

    @Test
    void testConstructor() {
        webClient.get()
                .uri("/constructor?name=Test&age=30&email=test@example.com")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> body.contains("Created:"));
    }

    @Test
    void testStableValues() {
        webClient.get()
                .uri("/stable/gravity?time=5.0")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> body.contains("Fall distance"));
    }
}
