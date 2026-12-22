package com.learning.flightservice.controller;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ResilienceController {

  private final CircuitBreaker crewServiceCircuitBreaker;

  @GetMapping("/api/resilience/crew-service")
  public CircuitStatus crewServiceCircuit() {
    var m = crewServiceCircuitBreaker.getMetrics();
    return new CircuitStatus(crewServiceCircuitBreaker.getState().name(), m.getFailureRate(),
        m.getNumberOfBufferedCalls(), m.getNumberOfFailedCalls());
  }

  public record CircuitStatus(String state, float failureRatePercent, int bufferedCalls, int failedCalls) {
  }
}