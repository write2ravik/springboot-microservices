package com.learning.crewservice.reservation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CrewReservationRepository extends JpaRepository<CrewReservation, Long> {

  Optional<CrewReservation> findByAssignmentId(Long assignmentId);

  Optional<CrewReservation> findFirstByCrewMemberIdAndStatusAndDepartureTimeBetween(
      Long crewMemberId, ReservationStatus status, LocalDateTime from, LocalDateTime to);

  List<CrewReservation> findByFlightIdAndStatus(Long flightId, ReservationStatus status);
}