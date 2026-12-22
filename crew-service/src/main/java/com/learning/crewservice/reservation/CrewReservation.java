package com.learning.crewservice.reservation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "crew_reservations")
@Getter
@Setter
@NoArgsConstructor
public class CrewReservation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private Long assignmentId;           // one decision per assignment → idempotency

  @Column(nullable = false)
  private Long crewMemberId;

  @Column(nullable = false)
  private Long flightId;

  @Column(nullable = false, length = 10)
  private String flightNumber;

  @Column(nullable = false)
  private LocalDateTime departureTime;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private ReservationStatus status;

  @Column(length = 200)
  private String reason;
}