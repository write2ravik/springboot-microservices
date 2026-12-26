package com.learning.flightservice.config;

import com.learning.flightservice.exception.CrewMemberNotFoundException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.micrometer.observation.ObservationRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Slf4j
@Configuration
@EnableConfigurationProperties(CrewServiceProperties.class)
public class CrewClientConfig {

//    @Bean
//    RestClient crewRestClient(CrewServiceProperties props) {
//        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
//        factory.setConnectTimeout(props.connectTimeout());
//        factory.setReadTimeout(props.readTimeout());
//        return RestClient.builder().baseUrl(props.baseUrl()).requestFactory(factory).build();
//    }

    @Bean
    @LoadBalanced
    RestClient.Builder loadBalancedRestClientBuilder(ObservationRegistry observationRegistry) {
        return RestClient.builder().observationRegistry(observationRegistry);   // keep tracing (13b)
    }

    @Bean
    RestClient crewRestClient(@LoadBalanced RestClient.Builder builder, CrewServiceProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(props.connectTimeout());
        factory.setReadTimeout(props.readTimeout());
        return builder.baseUrl(props.baseUrl())      // http://crew-service
                .requestFactory(factory)
                .build();
    }

    @Bean
    CircuitBreaker crewServiceCircuitBreaker(CrewServiceProperties props) {
        var c = props.circuit();
        CircuitBreaker cb = CircuitBreaker.of("crewService", CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(c.slidingWindowSize())
                .minimumNumberOfCalls(c.minimumCalls())
                .failureRateThreshold(c.failureRateThreshold())
                .waitDurationInOpenState(c.openDuration())
                .permittedNumberOfCallsInHalfOpenState(c.halfOpenCalls())
                .recordExceptions(ResourceAccessException.class)
                .ignoreExceptions(CrewMemberNotFoundException.class)
                .build());
        cb.getEventPublisher().onStateTransition(e ->
                log.warn("Circuit breaker crewService: {}", e.getStateTransition()));
        return cb;
    }

    @Bean
    Retry crewServiceRetry(CrewServiceProperties props) {
        var r = props.retry();
        Retry retry = Retry.of("crewService", RetryConfig.custom()
                .maxAttempts(r.maxAttempts())
                .intervalFunction(IntervalFunction.ofExponentialBackoff(r.initialBackoff().toMillis(), 2))
                .retryExceptions(ResourceAccessException.class)
                .ignoreExceptions(CrewMemberNotFoundException.class, CallNotPermittedException.class)
                .build());
        retry.getEventPublisher().onRetry(e ->
                log.warn("Retry {} for crew-service after: {}", e.getNumberOfRetryAttempts(),
                        e.getLastThrowable().getMessage()));
        return retry;
    }
}
