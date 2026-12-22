package com.learning.crewservice.reservation;

import java.time.LocalDateTime;

public record CrewAssignmentRequested(String eventId, Long assignmentId, Long flightId,
                                      String flightNumber, LocalDateTime departureTime, Long crewMemberId) {
}