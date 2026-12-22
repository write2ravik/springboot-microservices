package com.learning.crewservice.reservation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

  private static final int MIN_HOURS_BETWEEN_FLIGHTS = 6;
  private final CrewReservationRepository repository;

  @Transactional
  public CrewReservation decide(CrewAssignmentRequested req) {
    Optional<CrewReservation> existing = repository.findByAssignmentId(req.assignmentId());
    if (existing.isPresent()) {                       // idempotent: same request → same answer
      log.info("SAGA step 2: assignment {} already decided ({})", req.assignmentId(), existing.get().getStatus());
      return existing.get();
    }

    Optional<CrewReservation> clash = repository.findFirstByCrewMemberIdAndStatusAndDepartureTimeBetween(
        req.crewMemberId(), ReservationStatus.RESERVED,
        req.departureTime().minusHours(MIN_HOURS_BETWEEN_FLIGHTS),
        req.departureTime().plusHours(MIN_HOURS_BETWEEN_FLIGHTS));

    CrewReservation r = new CrewReservation();
    r.setAssignmentId(req.assignmentId());
    r.setCrewMemberId(req.crewMemberId());
    r.setFlightId(req.flightId());
    r.setFlightNumber(req.flightNumber());
    r.setDepartureTime(req.departureTime());
    if (clash.isPresent()) {
      r.setStatus(ReservationStatus.REJECTED);
      r.setReason("Already on flight " + clash.get().getFlightNumber() + " at " + clash.get().getDepartureTime());
    } else {
      r.setStatus(ReservationStatus.RESERVED);
    }
    return repository.save(r);
  }

  @Transactional
  public void releaseForFlight(FlightCancelled event) {          // the COMPENSATING transaction
    List<CrewReservation> active = repository.findByFlightIdAndStatus(event.flightId(), ReservationStatus.RESERVED);
    active.forEach(r -> {
      r.setStatus(ReservationStatus.RELEASED);
      r.setReason("Flight cancelled");
    });
    log.info("SAGA compensation: released {} reservation(s) for flight {}", active.size(), event.flightNumber());
  }
}
