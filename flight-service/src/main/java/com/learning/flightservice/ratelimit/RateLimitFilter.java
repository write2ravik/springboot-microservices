package com.learning.flightservice.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

  private final RateLimitProperties properties;
  private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();   // one bucket per client

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return !request.getRequestURI().startsWith("/api/");
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request,
                                  HttpServletResponse response,
                                  FilterChain chain) throws ServletException, IOException {
    String clientId = request.getHeader("X-Client-Id");
    String key = (clientId != null && !clientId.isBlank()) ? "client:" + clientId : "ip:" + request.getRemoteAddr();
    RateLimitProperties.Limit limit = properties.limitFor(clientId);

    TokenBucket bucket = buckets.computeIfAbsent(key, k -> new TokenBucket(limit.capacity(), limit.refillPerSecond()));
    TokenBucket.Result result = bucket.tryConsume();

    logger.info("RATE-LIMIT key=" + key + " bucket=" + System.identityHashCode(bucket) + " remaining=" + result.remaining());

    response.setHeader("X-RateLimit-Limit", String.valueOf(limit.capacity()));
    response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remaining()));

    if (!result.allowed()) {
      response.setStatus(429);
      response.setHeader("Retry-After", String.valueOf(result.retryAfterSeconds()));
      response.setContentType("application/problem+json");
      response.getWriter().write("""
          {"title":"Too Many Requests","status":429,"detail":"Rate limit exceeded. Retry after %d s."}"""
          .formatted(result.retryAfterSeconds()));
      return;                                   // stop here: the controller is never called
    }
    chain.doFilter(request, response);          // allowed: continue to the controller
  }
}