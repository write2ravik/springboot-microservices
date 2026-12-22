package com.learning.flightservice.service;

import com.learning.flightservice.client.CrewClient;
import com.learning.flightservice.client.CrewMemberDto;
import com.learning.flightservice.dto.AssignCrewBatchRequest;
import com.learning.flightservice.dto.AssignCrewRequest;
import com.learning.flightservice.dto.CreateFlightRequest;
import com.learning.flightservice.dto.CrewAssignmentResponse;
import com.learning.flightservice.dto.FlightResponse;
import com.learning.flightservice.dto.UpdateStatusRequest;
import com.learning.flightservice.entity.CrewAssignment;
import com.learning.flightservice.entity.CrewRole;
import com.learning.flightservice.entity.Flight;
import com.learning.flightservice.entity.FlightStatus;
import com.learning.flightservice.exception.CrewMemberNotFoundException;
import com.learning.flightservice.exception.FlightNotFoundException;
import com.learning.flightservice.outbox.OutboxWriter;
import com.learning.flightservice.repository.CrewAssignmentRepository;
import com.learning.flightservice.repository.FlightRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

  @Mock
  FlightRepository flightRepository;
  @Mock
  CrewAssignmentRepository crewAssignmentRepository;
  @Mock
  CrewClient crewClient;
  @Mock
  TransactionTemplate transactionTemplate;
  @Mock
  OutboxWriter outboxWriter;

  @InjectMocks
  FlightService flightService;

  @Test
  void create_upperCasesAirportCodes() {
    when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> {
      Flight f = inv.getArgument(0);
      f.setId(1L);
      f.setVersion(0L);
      return f;
    });

    FlightResponse response = flightService.create(
        new CreateFlightRequest("FB101", "sof", "lhr", LocalDateTime.now().plusDays(1)));

    assertThat(response.origin()).isEqualTo("SOF");
    assertThat(response.destination()).isEqualTo("LHR");
    assertThat(response.status()).isEqualTo("SCHEDULED");
  }

  @Test
  void getById_missingFlight_throwsNotFound() {
    when(flightRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> flightService.getById(99L))
        .isInstanceOf(FlightNotFoundException.class)
        .hasMessageContaining("99");
  }

  @Test
  void updateStatus_staleVersion_throwsAndDoesNotSave() {
    Flight flight = flight(1L, 5L);
    when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));

    assertThatThrownBy(() -> flightService.updateStatus(1L,
        new UpdateStatusRequest(FlightStatus.DELAYED, 4L)))
        .isInstanceOf(ObjectOptimisticLockingFailureException.class);

    verify(flightRepository, never()).saveAndFlush(any());
    assertThat(flight.getStatus()).isEqualTo(FlightStatus.SCHEDULED);
  }

  @Test
  void assignCrew_copiesCrewDetailsFromCrewService() {
    runTransactionsDirectly();
    Flight flight = flight(1L, 0L);
    flight.setCrewScheduleSynced(true);
    when(crewClient.getCrewMember(7L)).thenReturn(new CrewMemberDto(7L, "E700", "Anna"));
    when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
    when(crewAssignmentRepository.save(any(CrewAssignment.class))).thenAnswer(inv -> inv.getArgument(0));

    CrewAssignmentResponse response = flightService.assignCrew(1L, new AssignCrewRequest(7L, CrewRole.CAPTAIN));

    ArgumentCaptor<CrewAssignment> saved = ArgumentCaptor.forClass(CrewAssignment.class);
    verify(crewAssignmentRepository).save(saved.capture());
    assertThat(saved.getValue().getCrewMemberId()).isEqualTo(7L);
    assertThat(saved.getValue().getEmployeeNumber()).isEqualTo("E700");   // copied from crew-service
    assertThat(response.name()).isEqualTo("Anna");
    assertThat(response.status()).isEqualTo("PENDING");
    verify(outboxWriter).add(any(), any(), any(), any());   // reservation requested
  }

  @Test
  void assignCrewBatch_missingCrewMember_failsBeforeAnyDatabaseWork() {
    when(crewClient.getCrewMember(1L)).thenReturn(new CrewMemberDto(1L, "E100", "Anna"));
    when(crewClient.getCrewMember(999L)).thenThrow(new CrewMemberNotFoundException(999L));

    var request = new AssignCrewBatchRequest(List.of(
        new AssignCrewRequest(1L, CrewRole.CAPTAIN),
        new AssignCrewRequest(999L, CrewRole.FIRST_OFFICER)));

    assertThatThrownBy(() -> flightService.assignCrewBatch(1L, request))
        .isInstanceOf(CrewMemberNotFoundException.class);

    verifyNoInteractions(transactionTemplate, flightRepository, crewAssignmentRepository);   // never started
  }

  @Test
  void assignCrew_crewServiceDown_noTransactionStarted() {
    when(crewClient.getCrewMember(7L)).thenThrow(new ResourceAccessException("Connection refused"));

    assertThatThrownBy(() -> flightService.assignCrew(1L, new AssignCrewRequest(7L, CrewRole.CAPTAIN)))
        .isInstanceOf(ResourceAccessException.class);

    verifyNoInteractions(transactionTemplate);
  }

  // The mock TransactionTemplate just runs the code it is given, with no real transaction
  private void runTransactionsDirectly() {
    when(transactionTemplate.execute(any())).thenAnswer(inv -> {
      TransactionCallback<?> callback = inv.getArgument(0);
      return callback.doInTransaction(null);
    });
  }

  private Flight flight(Long id, Long version) {
    Flight f = new Flight();
    f.setId(id);
    f.setVersion(version);
    f.setFlightNumber("FB101");
    f.setOrigin("SOF");
    f.setDestination("LHR");
    f.setDepartureTime(LocalDateTime.now().plusDays(1));
    return f;
  }
}