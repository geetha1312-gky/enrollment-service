package com.example.enrollmentservice;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

@Component
public class CircuitBreakerEventLogger implements ApplicationRunner {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public CircuitBreakerEventLogger(
            CircuitBreakerRegistry circuitBreakerRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @Override
    public void run(ApplicationArguments args) {

        CircuitBreaker circuitBreaker =
                circuitBreakerRegistry.circuitBreaker(
                        "courseServiceCircuitBreaker");

        circuitBreaker.getEventPublisher()
                .onStateTransition(event ->
                        System.out.println(
                                "CIRCUIT BREAKER STATE CHANGED: "
                                + event.getStateTransition()
                        )
                );
    }
}