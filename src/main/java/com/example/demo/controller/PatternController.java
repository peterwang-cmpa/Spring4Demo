package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class PatternController {

    @GetMapping("/patterns")
    public Mono<String> patterns(@RequestParam(name = "input", required = false) String input) {
        // Primitive types in patterns (JEP 507) - Preview feature
        Object parsed = parseInput(input);

        // Demonstrating pattern matching with primitives (JEP 507)
        // Before: if (obj instanceof Integer) { Integer i = (Integer) obj; if (i > 0) ... }
        // After:  if (obj instanceof int i && i > 0) { ... }  - no boxing/unboxing!
        return switch (parsed) {
            case Integer i when i > 0 -> Mono.just("Positive int (pattern matched): " + i);
            case Integer i when i < 0 -> Mono.just("Negative int (pattern matched): " + i);
            case String s when !s.isEmpty() -> Mono.just("Non-empty String (pattern matched): " + s);
            case Number n -> Mono.just("Number (pattern matched): " + n);
            case null -> Mono.just("Null input");
            default -> Mono.just("Unknown type: " + parsed.getClass().getSimpleName());
        };
    }

    private Object parseInput(String input) {
        if (input == null) {
            return null;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return input; // Return as String
        }
    }
}
