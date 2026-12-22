package com.learning.flightservice.ratelimit;

public class TokenBucket {

  record Result(boolean allowed, long remaining, long retryAfterSeconds) {}

  private final long capacity;
  private final double tokensPerNano;
  private double tokens;
  private long lastRefillNanos;

  public TokenBucket(long capacity, double refillPerSecond) {
    this.capacity = capacity;
    this.tokensPerNano = refillPerSecond / 1_000_000_000.0;
    this.tokens = capacity;
    this.lastRefillNanos = System.nanoTime();
  }

  synchronized Result tryConsume() {               // synchronized: requests run on many threads
    refill();
    if (tokens >= 1) {
      tokens -= 1;
      return new Result(true, (long) tokens, 0);
    }
    long waitSeconds = (long) Math.ceil((1 - tokens) / tokensPerNano / 1_000_000_000.0);
    return new Result(false, 0, Math.max(waitSeconds, 1));
  }

  private void refill() {
    long now = System.nanoTime();
    tokens = Math.min(capacity, tokens + (now - lastRefillNanos) * tokensPerNano);
    lastRefillNanos = now;
  }

}
