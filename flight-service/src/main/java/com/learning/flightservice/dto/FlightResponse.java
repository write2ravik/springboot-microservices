package com.learning.flightservice.dto;

import com.learning.flightservice.entity.Flight;

import java.time.LocalDateTime;

public record FlightResponse(Long id, String flightNumber, String origin,
                             String destination, LocalDateTime departureTime, String status, Long version) {

  public static FlightResponse fromFlight(Flight f) {
    return new FlightResponse(f.getId(), f.getFlightNumber(), f.getOrigin(),
        f.getDestination(), f.getDepartureTime(), f.getStatus().name(), f.getVersion());
  }
}
