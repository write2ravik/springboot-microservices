package com.learning.flightservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "crew_assignments",
    uniqueConstraints = @UniqueConstraint(columnNames = {"flight_id", "crew_member_id"}))
@Getter
@Setter
@NoArgsConstructor
public class CrewAssignment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "flight_id")
  private Flight flight;

  @Column(name = "crew_member_id", nullable = false)
  private Long crewMemberId;          // ID in crew-service; no foreign key, it's another database

  @Column(nullable = false, length = 20)
  private String employeeNumber;      // copy taken from crew-service at assignment time

  @Column(nullable = false)
  private String crewName;            // copy taken from crew-service at assignment time

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private CrewRole crewRole;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private AssignmentStatus status = AssignmentStatus.PENDING;

  @Column(length = 200)
  private String statusReason;

  private boolean synced = false;
}
