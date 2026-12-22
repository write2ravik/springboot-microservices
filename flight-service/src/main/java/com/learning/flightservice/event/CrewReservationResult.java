package com.learning.flightservice.event;

public record CrewReservationResult(String eventId, Long assignmentId, Long crewMemberId,
                                    boolean reserved, String reason) {
}