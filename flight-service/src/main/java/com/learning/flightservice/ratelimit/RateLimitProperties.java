package com.learning.flightservice.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties(prefix = "rate-limit")
public record RateLimitProperties(Limit defaults, Map<String, Limit> clients) {

  public record Limit(long capacity, double refillPerSecond) {}

  /** The limit for a known client ID, otherwise the default limit. */
  public Limit limitFor(String clientId) {
    if (clientId != null && clients != null && clients.containsKey(clientId)) {
      return clients.get(clientId);
    }
    return defaults;
  }
}
