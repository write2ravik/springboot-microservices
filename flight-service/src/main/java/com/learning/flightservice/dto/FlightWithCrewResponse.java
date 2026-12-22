package com.learning.flightservice.dto;

import com.learning.flightservice.entity.Flight;
import java.util.List;

public record FlightWithCrewResponse(Long id, String flightNumber,
                                     List<CrewAssignmentResponse> crew) {

  public static FlightWithCrewResponse from(Flight f) {
    return new FlightWithCrewResponse(f.getId(), f.getFlightNumber(),
        f.getCrewAssignments().stream().map(CrewAssignmentResponse::from).toList());
  }
}