package com.learning.flightservice;

import com.learning.flightservice.client.CrewClient;
import com.learning.flightservice.client.CrewMemberDto;
import com.learning.flightservice.config.KafkaTopicConfig;
import com.learning.flightservice.dto.AssignCrewBatchRequest;
import com.learning.flightservice.dto.AssignCrewRequest;
import com.learning.flightservice.dto.CreateFlightRequest;
import com.learning.flightservice.dto.FlightResponse;
import com.learning.flightservice.dto.UpdateStatusRequest;
import com.learning.flightservice.entity.CrewAssignment;
import com.learning.flightservice.entity.CrewRole;
import com.learning.flightservice.entity.Flight;
import com.learning.flightservice.entity.FlightStatus;
import com.learning.flightservice.event.CrewReservationResult;
import com.learning.flightservice.exception.CrewMemberNotFoundException;
import com.learning.flightservice.outbox.OutboxEventRepository;
import com.learning.flightservice.repository.FlightRepository;
import com.learning.flightservice.saga.AssignmentSagaService;
import com.learning.flightservice.service.CrewSyncService;
import com.learning.flightservice.service.FlightService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
    "app.scheduling.enabled=false",
    "spring.datasource.url=jdbc:postgresql://localhost:5432/flights_test",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.kafka.admin.auto-create=false",
    "spring.kafka.listener.auto-startup=false"
})
class FlightServiceIntegrationTest {

  private static final AtomicLong CREW_IDS = new AtomicLong(1000);

  @Autowired
  FlightService flightService;
  @Autowired
  CrewSyncService crewSyncService;
  @Autowired
  FlightRepository flightRepository;
  @Autowired
  AssignmentSagaService assignmentSagaService;

  @MockitoBean
  CrewClient crewClient;   // replaces the real HTTP client in the Spring context
  @Autowired
  OutboxEventRepository outboxEventRepository;
  // @MockitoBean CrewEventPublisher crewEventPublisher;

  // ---------- transactions ----------

  @Test
  void assignCrewBatch_missingCrew_savesNothing() {
    Long flightId = newFlight();
    Long crewId = crewMemberExists();
    when(crewClient.getCrewMember(999_999L)).thenThrow(new CrewMemberNotFoundException(999_999L));

    var request = batch(crewId, 999_999L);

    assertThatThrownBy(() -> flightService.assignCrewBatch(flightId, request))
        .isInstanceOf(CrewMemberNotFoundException.class);
    assertThat(flightWithCrew(flightId).getCrewAssignments()).isEmpty();
  }

  @Test
  void assignCrewBatch_duplicateInsideBatch_rollsBackTheFirstInsert() {
    Long flightId = newFlight();
    Long crewId = crewMemberExists();

    var request = batch(crewId, crewId);   // same person twice: 2nd insert breaks the unique key

    // If you added your own 409 check, expect your exception type here instead
    assertThatThrownBy(() -> flightService.assignCrewBatch(flightId, request))
        .isInstanceOf(DataIntegrityViolationException.class);
    assertThat(flightWithCrew(flightId).getCrewAssignments()).isEmpty();   // 1st insert rolled back
  }

  @Test
  void assignCrew_crewServiceDown_savesNothing() {
    Long flightId = newFlight();
    when(crewClient.getCrewMember(5L)).thenThrow(new ResourceAccessException("Connection refused"));

    assertThatThrownBy(() -> flightService.assignCrew(flightId, new AssignCrewRequest(5L, CrewRole.CAPTAIN)))
        .isInstanceOf(ResourceAccessException.class);
    assertThat(flightWithCrew(flightId).getCrewAssignments()).isEmpty();
  }

  // ---------- optimistic locking ----------

  @Test
  void updateStatus_incrementsVersionInDatabase() {
    Long flightId = newFlight();

    FlightResponse updated = flightService.updateStatus(flightId,
        new UpdateStatusRequest(FlightStatus.DELAYED, 0L));

    assertThat(updated.version()).isEqualTo(1L);
    assertThat(flightRepository.findById(flightId).orElseThrow().getVersion()).isEqualTo(1L);
  }

  @Test
  void staleCopy_isRejectedByHibernateVersionCheck() {
    Long flightId = newFlight();
    Flight copyA = flightRepository.findById(flightId).orElseThrow();
    Flight copyB = flightRepository.findById(flightId).orElseThrow();

    copyA.setStatus(FlightStatus.DELAYED);
    flightRepository.save(copyA);

    copyB.setStatus(FlightStatus.CANCELLED);
    assertThatThrownBy(() -> flightRepository.save(copyB))
        .isInstanceOf(OptimisticLockingFailureException.class);
  }

  // ---------- sync job ----------

  @Test
  void syncFlight_marksAssignmentsAndFlightAsSynced() {
    Long flightId = newFlight();
    Long crewId = crewMemberExists();
    var assignment = flightService.assignCrew(flightId, new AssignCrewRequest(crewId, CrewRole.CAPTAIN));
    assignmentSagaService.onReservationResult(
        new CrewReservationResult("r-" + assignment.assignmentId(), assignment.assignmentId(), crewId, true, null));

    crewSyncService.syncFlight(flightId);

    Flight synced = flightWithCrew(flightId);
    assertThat(synced.isCrewScheduleSynced()).isTrue();
    assertThat(synced.getCrewAssignments()).allMatch(CrewAssignment::isSynced);
    assertThat(flightRepository.findUnsyncedFlightIds()).doesNotContain(flightId);
  }

  @Test
  void syncFlight_writesOneOutboxRowPerNewAssignment() {
    Long flightId = newFlight();
    Long crewId = crewMemberExists();
    var assignment = flightService.assignCrew(flightId, new AssignCrewRequest(crewId, CrewRole.CAPTAIN));
    assignmentSagaService.onReservationResult(
        new CrewReservationResult("r-" + assignment.assignmentId(), assignment.assignmentId(), crewId, true, null));

    crewSyncService.syncFlight(flightId);

    var rows = outboxEventRepository.findTop50ByPublishedAtIsNullOrderByIdAsc().stream()
        .filter(r -> r.getTopic().equals(KafkaTopicConfig.CREW_SCHEDULE_TOPIC)
            && r.getMessageKey().equals(String.valueOf(flightId)))
        .toList();
    assertThat(rows).hasSize(1);
    assertThat(rows.get(0).getPayload()).contains("\"role\":\"CAPTAIN\"");
  }

  // ---------- helpers ----------

  /**
   * Tells the mock CrewClient that a crew member with a new id exists, and returns that id.
   */
  private Long crewMemberExists() {
    long id = CREW_IDS.incrementAndGet();
    when(crewClient.getCrewMember(id)).thenReturn(new CrewMemberDto(id, "E" + id, "Test " + id));
    return id;
  }

  private Long newFlight() {
    String number = "FB" + ThreadLocalRandom.current().nextInt(1000, 10000);
    return flightService.create(new CreateFlightRequest(number, "SOF", "LHR",
        LocalDateTime.now().plusDays(1))).id();
  }

  private AssignCrewBatchRequest batch(Long firstCrewId, Long secondCrewId) {
    return new AssignCrewBatchRequest(List.of(
        new AssignCrewRequest(firstCrewId, CrewRole.CAPTAIN),
        new AssignCrewRequest(secondCrewId, CrewRole.FIRST_OFFICER)));
  }

  private Flight flightWithCrew(Long flightId) {
    return flightRepository.findAllWithCrew().stream()
        .filter(f -> f.getId().equals(flightId))
        .findFirst().orElseThrow();
  }
}