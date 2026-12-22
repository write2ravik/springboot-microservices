package com.learning.flightservice.service;

import com.learning.flightservice.config.KafkaTopicConfig;
import com.learning.flightservice.entity.AssignmentStatus;
import com.learning.flightservice.entity.CrewAssignment;
import com.learning.flightservice.entity.Flight;
import com.learning.flightservice.event.CrewScheduleEvent;
import com.learning.flightservice.exception.FlightNotFoundException;
import com.learning.flightservice.outbox.OutboxWriter;
import com.learning.flightservice.repository.FlightRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
public class CrewSyncService {

  private final FlightRepository flightRepository;
  private final OutboxWriter outboxWriter;

  public CrewSyncService(FlightRepository flightRepository,
                         OutboxWriter outboxWriter) {
    this.flightRepository = flightRepository;
    this.outboxWriter = outboxWriter;
  }

  @Transactional
  public void syncFlight(Long flightId) {
    Flight flight = flightRepository.findByIdForUpdate(flightId)
        .orElseThrow(() -> new FlightNotFoundException(flightId));

    if (flight.isCrewScheduleSynced()) {
      log.info("Flight {} already synced, skipping ", flight.getFlightNumber());
      return;
    }

    for (CrewAssignment ca : flight.getCrewAssignments()) {
      if (ca.isSynced() || ca.getStatus() != AssignmentStatus.CONFIRMED) {
        continue;
      }

      CrewScheduleEvent event = new CrewScheduleEvent(
          "assignment-" + ca.getId(),              // same ID if this assignment is ever re-sent
          flight.getId(), flight.getFlightNumber(), flight.getDepartureTime(),
          ca.getCrewMemberId(), ca.getEmployeeNumber(), ca.getCrewName(),
          ca.getCrewRole().name(), Instant.now());
      outboxWriter.add(KafkaTopicConfig.CREW_SCHEDULE_TOPIC, String.valueOf(flight.getId()), event.eventId(), event);
      ca.setSynced(true);
    }
    flight.setCrewScheduleSynced(true);
  }
}
