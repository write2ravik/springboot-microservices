package com.learning.flightservice.event;

import java.time.Instant;
import java.time.LocalDateTime;

public record CrewScheduleEvent(
    String eventId,             // stable ID, so consumers can detect duplicates
    Long flightId,
    String flightNumber,
    LocalDateTime departureTime,
    Long crewMemberId,
    String employeeNumber,
    String crewName,
    String role,
    Instant occurredAt) {}