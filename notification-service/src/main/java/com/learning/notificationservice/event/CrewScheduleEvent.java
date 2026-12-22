package com.learning.notificationservice.event;

import java.time.Instant;
import java.time.LocalDateTime;

public record CrewScheduleEvent(
    String eventId,
    Long flightId,
    String flightNumber,
    LocalDateTime departureTime,
    Long crewMemberId,
    String employeeNumber,
    String crewName,
    String role,
    Instant occurredAt) {}