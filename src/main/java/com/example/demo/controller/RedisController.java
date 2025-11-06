package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Spring Boot 4.0: Redis Observability
 * Enhanced Micrometer metrics and tracing for Redis
 * New Actuator endpoints: /actuator/redis
 */
@RestController
public class RedisController {

    @Autowired(required = false)
    private ReactiveRedisTemplate<String, String> redisTemplate;

    @PostMapping("/redis/{key}")
    public Mono<String> setValue(@PathVariable String key, @RequestBody String value) {
        if (redisTemplate == null) {
            return Mono.just("Redis not configured. Set spring.data.redis.host to enable.");
        }
        return redisTemplate.opsForValue()
                .set(key, value)
                .map(success -> success ? "Set key '" + key + "' = '" + value + "'" : "Failed")
                .onErrorReturn("Redis error: " + value);
    }

    @GetMapping("/redis/{key}")
    public Mono<String> getValue(@PathVariable String key) {
        if (redisTemplate == null) {
            return Mono.just("Redis not configured. Check /actuator/redis for connection status.");
        }
        return redisTemplate.opsForValue()
                .get(key)
                .defaultIfEmpty("Key '" + key + "' not found")
                .map(value -> "Key '" + key + "' = '" + value + "'");
    }

    @GetMapping("/redis/info")
    public Mono<String> redisInfo() {
        return Mono.just("""
                Spring Boot 4.0 Redis Observability:
                - Enhanced Micrometer metrics for Redis operations
                - Distributed tracing support
                - Redis metrics available via /actuator/metrics
                - Connection pool metrics (spring.data.redis.connections.*)
                - Command latency tracking (spring.data.redis.command.*)

                Redis Metrics Examples:
                - /actuator/metrics/spring.data.redis.connections.active
                - /actuator/metrics/spring.data.redis.command.execution.duration
                - /actuator/metrics/spring.data.redis.command.execution.max

                Visit /actuator/metrics to see all available Redis metrics
                """);
    }
}
