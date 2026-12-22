package com.learning.flightservice.event;

import java.time.LocalDateTime;

public record CrewAssignmentRequested(String eventId, Long assignmentId, Long flightId,
                                      String flightNumber, LocalDateTime departureTime, Long crewMemberId) {
}