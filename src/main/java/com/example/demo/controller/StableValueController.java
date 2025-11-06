package com.example.demo.controller;

import com.example.demo.service.StableValueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Demonstrates Stable Values (JEP 502) - Preview feature
 * Stable values provide JVM-level constant optimization
 */
@RestController
public class StableValueController {

    @Autowired
    private StableValueService stableValueService;

    @GetMapping("/stable/gravity")
    public Mono<String> gravity(@RequestParam(name = "time", defaultValue = "5.0") double time) {
        double distance = stableValueService.calculateFallDistance(time);
        return Mono.just(String.format(
            "Fall distance after %.2f seconds: %.2f meters (using stable GRAVITY constant)", 
            time, distance));
    }

    @GetMapping("/stable/circle")
    public Mono<String> circle(@RequestParam(name = "radius", defaultValue = "10.0") double radius) {
        double area = stableValueService.calculateCircleArea(radius);
        return Mono.just(String.format(
            "Circle area (radius=%.2f): %.2f (using stable PI constant)", 
            radius, area));
    }

    @GetMapping("/stable/api")
    public Mono<String> apiUrl(@RequestParam(name = "endpoint", defaultValue = "/users") String endpoint) {
        String url = stableValueService.buildApiUrl(endpoint);
        return Mono.just("API URL: " + url + " (built with stable constant)");
    }

    @GetMapping("/stable/retries")
    public Mono<String> retries() {
        int max = stableValueService.getMaxRetries();
        return Mono.just("Max retries: " + max + " (from stable value)");
    }
}

