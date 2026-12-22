package com.learning.crewservice.schedule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class CrewScheduleProjector {

  private final CrewScheduleRepository repository;

  public CrewScheduleProjector(CrewScheduleRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public void apply(CrewScheduleEvent event) {
    if (repository.existsByEventId(event.eventId())) {
      log.info("Schedule: event {} already applied, skipping", event.eventId());
      return;
    }

    CrewScheduleEntry entry = new CrewScheduleEntry();
    entry.setEventId(event.eventId());
    entry.setCrewMemberId(event.crewMemberId());
    entry.setFlightId(event.flightId());
    entry.setFlightNumber(event.flightNumber());
    entry.setDepartureTime(event.departureTime());
    entry.setRole(event.role());
    entry.setAssignedAt(event.occurredAt());
    repository.save(entry);
    log.info("Schedule: crew member {} is {} on {}", event.crewMemberId(), event.role(), event.flightNumber());
  }
}
