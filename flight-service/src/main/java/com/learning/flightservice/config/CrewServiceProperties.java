package com.learning.flightservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.time.Duration;

@ConfigurationProperties(prefix = "crew-service")
public record CrewServiceProperties(
    String baseUrl,
    Duration connectTimeout,
    Duration readTimeout,
    RetrySettings retry,
    CircuitSettings circuit) {

  public record RetrySettings(int maxAttempts, Duration initialBackoff) {
  }

  public record CircuitSettings(int slidingWindowSize, int minimumCalls,
                                float failureRateThreshold, Duration openDuration, int halfOpenCalls) {
  }
}