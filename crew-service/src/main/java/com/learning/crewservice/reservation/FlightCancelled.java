package com.learning.crewservice.reservation;

public record FlightCancelled(String eventId, Long flightId, String flightNumber) {}