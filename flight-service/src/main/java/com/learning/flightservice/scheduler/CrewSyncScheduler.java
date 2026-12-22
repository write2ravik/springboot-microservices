package com.learning.flightservice.scheduler;

import com.learning.flightservice.repository.FlightRepository;
import com.learning.flightservice.service.CrewSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class CrewSyncScheduler {

  private final FlightRepository flightRepository;
  private final CrewSyncService crewSyncService;

  public CrewSyncScheduler(FlightRepository flightRepository,
                           CrewSyncService crewSyncService) {
    this.flightRepository = flightRepository;
    this.crewSyncService = crewSyncService;
  }

  @Scheduled (fixedDelay = 30_000)
  public void syncFlights() {
    List<Long> flightIds = flightRepository.findUnsyncedFlightIds();
    log.info("Crew sync run: {} flight(s) to sync", flightIds.size());

    for (Long id : flightIds) {
      try {
        crewSyncService.syncFlight(id);
      } catch (Exception e) {
        log.error("Failed to sync flight {}", id, e);
      }
    }
  }
}
