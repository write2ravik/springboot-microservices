package com.learning.flightservice.exception;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(FlightNotFoundException.class)
  public ProblemDetail handleNotFound(FlightNotFoundException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  @ExceptionHandler(CrewMemberNotFoundException.class)
  public ProblemDetail handleCrewNotFound(CrewMemberNotFoundException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  @ExceptionHandler(OptimisticLockingFailureException.class)
  public ProblemDetail handleConflict(OptimisticLockingFailureException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
        "Flight was changed by someone else. Reload and try again.");
  }

  @ExceptionHandler(ResourceAccessException.class)
  public ProblemDetail handleCrewServiceDown(ResourceAccessException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
        "Crew service is not reachable. Try again later.");
  }

  @ExceptionHandler(CallNotPermittedException.class)
  public ProblemDetail handleCircuitOpen(CallNotPermittedException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
        "Crew service is temporarily unavailable (circuit open). Try again later.");
  }
}
