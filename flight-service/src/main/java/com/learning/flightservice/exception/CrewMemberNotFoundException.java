package com.learning.flightservice.exception;

public class CrewMemberNotFoundException extends RuntimeException {
  public CrewMemberNotFoundException(Long id) {
    super("Crew member not found: " + id);
  }
}