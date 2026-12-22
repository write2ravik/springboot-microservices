package com.learning.crewservice.reservation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class ReservationListener {

  private final ReservationService reservationService;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  public ReservationListener(ReservationService reservationService,
                             KafkaTemplate<String, Object> kafkaTemplate) {
    this.reservationService = reservationService;
    this.kafkaTemplate = kafkaTemplate;
  }

  @KafkaListener(topics = "crew-assignment-requested",
      groupId = "crew-service-reservations",
      properties = "spring.json.value.default.type=com.learning.crewservice.reservation.CrewAssignmentRequested")
  public void onRequest(CrewAssignmentRequested req) throws Exception {
    CrewReservation r = reservationService.decide(req);                 // 1. local transaction, committed
    boolean reserved = r.getStatus() == ReservationStatus.RESERVED;
    CrewReservationResult result = new CrewReservationResult(
        "reservation-result-" + req.assignmentId(), req.assignmentId(), req.crewMemberId(), reserved, r.getReason());

    kafkaTemplate.send("crew-reservation-results", String.valueOf(req.flightId()), result)
        .get(5, TimeUnit.SECONDS);                                  // 2. reply, and wait for Kafka
    log.info("SAGA step 2: assignment {} → {}", req.assignmentId(),
        reserved ? "RESERVED" : "REJECTED (" + r.getReason() + ")");
  }

  @KafkaListener(topics = "flight-cancelled",
      groupId = "crew-service-cancellations",
      properties = "spring.json.value.default.type=com.learning.crewservice.reservation.FlightCancelled")
  public void onFlightCancelled(FlightCancelled event) {
    reservationService.releaseForFlight(event);
  }
}