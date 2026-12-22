package com.learning.flightservice.event;

public record FlightCancelled(String eventId, Long flightId, String flightNumber) {
}
