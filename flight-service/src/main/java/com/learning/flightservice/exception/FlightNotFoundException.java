package com.learning.flightservice.exception;

import lombok.experimental.StandardException;

@StandardException
public class FlightNotFoundException extends RuntimeException {

  public FlightNotFoundException(Long id) {
    super("Flight not found: " + id);
  }
}
