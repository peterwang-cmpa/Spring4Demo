package com.example.demo.controller;

// Vector API - in Java 19+ it's in java.util.vector, in earlier versions use jdk.incubator.vector
// For Java 25, try: import java.util.vector.*; or use incubator version if needed
import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorSpecies;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Arrays;

@RestController
public class VectorController {

    private static final VectorSpecies<Float> SPECIES = FloatVector.SPECIES_128;

    /**
     * Demonstrates Vector API (JEP 508) - Incubator
     * Uses CPU SIMD instructions (AVX, SSE) for 2-4x faster numerics
     */
    @GetMapping("/vector")
    public Mono<String> vectorCompute() {
        float[] a = { 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f };
        float[] b = { 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 7.0f, 8.0f, 9.0f };
        float[] result = new float[a.length];

        // Vector API performs SIMD operations (single instruction, multiple data)
        // Processes multiple elements in parallel using CPU vector registers
        for (int i = 0; i < a.length; i += SPECIES.length()) {
            var mask = SPECIES.indexInRange(i, a.length);
            FloatVector va = FloatVector.fromArray(SPECIES, a, i, mask);
            FloatVector vb = FloatVector.fromArray(SPECIES, b, i, mask);
            FloatVector vc = va.mul(vb).add(va); // Vectorized: (a * b) + a
            vc.intoArray(result, i, mask);
        }

        return Mono.just(String.format(
            "Vector computation: %s (SIMD optimized via Vector API)", 
            Arrays.toString(result)));
    }

    @GetMapping("/vector/performance")
    public Mono<String> vectorPerformance() {
        int size = 1_000_000;
        float[] a = new float[size];
        float[] b = new float[size];
        float[] result = new float[size];
        
        // Initialize arrays
        for (int i = 0; i < size; i++) {
            a[i] = i * 0.1f;
            b[i] = i * 0.2f;
        }

        long start = System.nanoTime();
        
        // Vectorized computation
        for (int i = 0; i < a.length; i += SPECIES.length()) {
            var mask = SPECIES.indexInRange(i, a.length);
            FloatVector va = FloatVector.fromArray(SPECIES, a, i, mask);
            FloatVector vb = FloatVector.fromArray(SPECIES, b, i, mask);
            FloatVector vc = va.mul(vb).add(va);
            vc.intoArray(result, i, mask);
        }
        
        long vectorTime = System.nanoTime() - start;
        
        // Traditional scalar computation for comparison
        float[] scalarResult = new float[size];
        start = System.nanoTime();
        for (int i = 0; i < size; i++) {
            scalarResult[i] = (a[i] * b[i]) + a[i];
        }
        long scalarTime = System.nanoTime() - start;

        return Mono.just(String.format(
            "Vector API: %d ns | Scalar: %d ns | Speedup: %.2fx (sample of %d elements)",
            vectorTime, scalarTime, (double) scalarTime / vectorTime, size));
    }
}
