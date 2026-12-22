package com.learning.crewservice.reservation;

public record CrewReservationResult(String eventId, Long assignmentId, Long crewMemberId,
                                    boolean reserved, String reason) {}