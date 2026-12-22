package com.learning.flightservice.client;

import com.learning.flightservice.exception.CrewMemberNotFoundException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.function.Supplier;

@Slf4j
@Component
public class CrewClient {

  private final RestClient crewRestClient;
  private final CircuitBreaker crewServiceCircuitBreaker;
  private final Retry crewServiceRetry;

  public CrewClient(RestClient restClient, CircuitBreaker circuitBreaker, Retry retry) {
    this.crewRestClient = restClient;
    this.crewServiceCircuitBreaker = circuitBreaker;
    this.crewServiceRetry = retry;
  }

  public CrewMemberDto getCrewMember(Long id) {
    Supplier<CrewMemberDto> call = () -> crewRestClient.get()
        .uri("/api/crew/{id}", id)
        .retrieve()
        .onStatus(status -> status.value() == 404,
            (request, response) -> {
              throw new CrewMemberNotFoundException(id);
            })
        .body(CrewMemberDto.class);

    return Retry.decorateSupplier(crewServiceRetry,
        CircuitBreaker.decorateSupplier(crewServiceCircuitBreaker, call)).get();
  }

}
