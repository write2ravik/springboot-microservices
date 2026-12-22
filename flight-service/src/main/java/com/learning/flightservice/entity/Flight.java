package com.learning.flightservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "flights")
@Getter
@Setter
@NoArgsConstructor
public class Flight {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 10)
  private String flightNumber;

  @Column(nullable = false, length = 3)
  private String origin;

  @Column(nullable = false, length = 3)
  private String destination;

  @Column(nullable = false)
  private LocalDateTime departureTime;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private FlightStatus status = FlightStatus.SCHEDULED;

  @OneToMany(mappedBy = "flight")
  private List<CrewAssignment> crewAssignments = new ArrayList<>();

  @Column(nullable = false)
  private boolean crewScheduleSynced = false;

  @Version
  private Long version;
}
