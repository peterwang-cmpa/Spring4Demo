package com.example.demo.controller;

import com.example.demo.service.ComputeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

// StructuredTaskScope (JEP 505) and ScopedValue (JEP 506) - available in Java 21+ (final in Java 25)
import com.example.demo.util.ShutdownOnFailureScope;
import java.util.concurrent.Future;
import java.lang.ScopedValue; // JEP 506 - Scoped Values (in java.lang package)

@RestController
public class ConcurrencyController {

    @Autowired
    private ComputeService computeService;

    final static ScopedValue<Long> USER_ID = ScopedValue.newInstance(); // ScopedValue

    @GetMapping("/concurrency")
    public Mono<String> concurrency() {
        return Mono.fromCallable(this::runStructuredTask);
    }

    private String runStructuredTask() throws Exception {
        // ScopedValue for immutable sharing (JEP 506)
        // Scoped values are immutable, thread-safe, and cheaper than ThreadLocal
        return ScopedValue.where(USER_ID, 123L).call(() -> {
            // Structured Concurrency (JEP 505) - Preview feature
            // StructuredTaskScope treats task groups as single units with auto-cancellation
            // Using custom ShutdownOnFailureScope that extends StructuredTaskScope
            try (var scope = new ShutdownOnFailureScope()) {
                Future<Double> area1 = scope.fork(() -> computeService.computeCircleArea(5.0));
                Future<Double> area2 = scope.fork(() -> computeService.computeCircleArea(10.0));
                Future<Double> area3 = scope.fork(() -> computeService.computeCircleArea(15.0));

                scope.join(); // Wait for all tasks
                scope.throwIfFailed(); // Auto-cancel on any failure

                // Get results
                Double result1 = area1.resultNow();
                Double result2 = area2.resultNow();
                Double result3 = area3.resultNow();

                // Access ScopedValue within the structured scope
                return String.format("User %d: Areas = [%.2f, %.2f, %.2f]", 
                    USER_ID.get(), result1, result2, result3);
            } catch (Exception e) {
                return "Error in structured concurrency: " + e.getMessage();
            }
        });
    }
}
