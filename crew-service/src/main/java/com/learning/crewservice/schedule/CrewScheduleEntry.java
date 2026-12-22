package com.learning.crewservice.schedule;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "crew_schedule",
    indexes = @Index(name = "idx_crew_schedule_member", columnList = "crew_member_id, departure_time"))
@Getter
@Setter
@NoArgsConstructor
public class CrewScheduleEntry {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 100)
  private String eventId;              // idempotency: each event is applied once

  @Column(name = "crew_member_id", nullable = false)
  private Long crewMemberId;

  @Column(nullable = false)
  private Long flightId;

  @Column(nullable = false, length = 10)
  private String flightNumber;

  @Column(name = "departure_time", nullable = false)
  private LocalDateTime departureTime;

  @Column(nullable = false, length = 20)
  private String role;

  @Column(nullable = false)
  private Instant assignedAt;
}