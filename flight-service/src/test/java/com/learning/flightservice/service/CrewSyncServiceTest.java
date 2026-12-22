package com.learning.flightservice.service;

import com.learning.flightservice.entity.AssignmentStatus;
import com.learning.flightservice.entity.CrewAssignment;
import com.learning.flightservice.entity.CrewRole;
import com.learning.flightservice.entity.Flight;
import com.learning.flightservice.outbox.OutboxWriter;
import com.learning.flightservice.repository.FlightRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CrewSyncServiceTest {

  @Mock
  FlightRepository flightRepository;
  // @Mock CrewEventPublisher crewEventPublisher;
  @Mock
  OutboxWriter outboxWriter;
  @InjectMocks
  CrewSyncService crewSyncService;

  @Test
  void syncFlight_marksOnlyUnsyncedAssignments_andTheFlight() {
    Flight flight = flight();
    CrewAssignment alreadySynced = assignment(flight, "E100", true);
    CrewAssignment fresh = assignment(flight, "E200", false);
    flight.getCrewAssignments().addAll(List.of(alreadySynced, fresh));
    when(flightRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(flight));

    crewSyncService.syncFlight(1L);

    assertThat(fresh.isSynced()).isTrue();
    assertThat(flight.isCrewScheduleSynced()).isTrue();
    verify(outboxWriter, times(1)).add(any(), any(), any(), any());
  }

  @Test
  void syncFlight_alreadySynced_changesNothing() {
    Flight flight = flight();
    flight.setCrewScheduleSynced(true);                   // someone else synced it first
    CrewAssignment a = assignment(flight, "E100", false);
    flight.getCrewAssignments().add(a);
    when(flightRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(flight));

    crewSyncService.syncFlight(1L);

    assertThat(a.isSynced()).isFalse();                   // skipped: the re-check after locking works
  }

  @Test
  void syncFlight_usesTheLockingQuery() {
    Flight flight = flight();
    when(flightRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(flight));

    crewSyncService.syncFlight(1L);

    verify(flightRepository).findByIdForUpdate(1L);
    verify(flightRepository, never()).findById(any());   // the plain findById would mean no lock
  }

  private Flight flight() {
    Flight f = new Flight();
    f.setId(1L);
    f.setFlightNumber("FB101");
    return f;
  }

  private CrewAssignment assignment(Flight f, String employeeNumber, boolean synced) {
    CrewAssignment a = new CrewAssignment();
    a.setFlight(f);
    a.setCrewMemberId(1L);
    a.setEmployeeNumber(employeeNumber);
    a.setCrewName("Test");
    a.setCrewRole(CrewRole.CABIN_CREW);
    a.setSynced(synced);
    a.setStatus(AssignmentStatus.CONFIRMED);
    return a;
  }
}