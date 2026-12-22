package com.learning.flightservice.service;

import com.learning.flightservice.client.CrewClient;
import com.learning.flightservice.client.CrewMemberDto;
import com.learning.flightservice.config.KafkaTopicConfig;
import com.learning.flightservice.dto.AssignCrewBatchRequest;
import com.learning.flightservice.dto.AssignCrewRequest;
import com.learning.flightservice.dto.CreateFlightRequest;
import com.learning.flightservice.dto.CrewAssignmentResponse;
import com.learning.flightservice.dto.FlightResponse;
import com.learning.flightservice.dto.FlightWithCrewResponse;
import com.learning.flightservice.dto.UpdateStatusRequest;
import com.learning.flightservice.entity.CrewAssignment;
import com.learning.flightservice.entity.CrewRole;
import com.learning.flightservice.entity.Flight;
import com.learning.flightservice.entity.FlightStatus;
import com.learning.flightservice.event.CrewAssignmentRequested;
import com.learning.flightservice.event.FlightCancelled;
import com.learning.flightservice.exception.FlightNotFoundException;
import com.learning.flightservice.outbox.OutboxWriter;
import com.learning.flightservice.repository.CrewAssignmentRepository;
import com.learning.flightservice.repository.FlightRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class FlightService {

  private final FlightRepository flightRepository;
  private final CrewAssignmentRepository crewAssignmentRepository;
  private final CrewClient crewClient;
  private final TransactionTemplate transactionTemplate;   // provided by Spring Boot automatically
  private final OutboxWriter outboxWriter;

  public FlightService(FlightRepository flightRepository,
                       CrewAssignmentRepository crewAssignmentRepository,
                       CrewClient crewClient,
                       TransactionTemplate transactionTemplate,
                       OutboxWriter outboxWriter) {
    this.flightRepository = flightRepository;
    this.crewAssignmentRepository = crewAssignmentRepository;
    this.crewClient = crewClient;
    this.transactionTemplate = transactionTemplate;
    this.outboxWriter = outboxWriter;
  }

  @Transactional
  public FlightResponse create(CreateFlightRequest request) {
    Flight flight = new Flight();
    flight.setFlightNumber(request.flightNumber());
    flight.setOrigin(request.origin().toUpperCase());
    flight.setDestination(request.destination().toUpperCase());
    flight.setDepartureTime(request.departureTime());
    return FlightResponse.fromFlight(flightRepository.save(flight));
  }

  @Transactional(readOnly = true)
  public FlightResponse getById(Long id) throws FlightNotFoundException {
    return flightRepository.findById(id)
        .map(FlightResponse::fromFlight)
        .orElseThrow(() -> new FlightNotFoundException(id));
  }

  @Transactional(readOnly = true)
  public List<FlightResponse> getAll() {
    return flightRepository.findAll()
        .stream().map(FlightResponse::fromFlight)
        .toList();
  }

//  @Transactional
//  public CrewAssignmentResponse assignCrew(Long flightId, AssignCrewRequest request) {
//    Flight flight = flightRepository.findById(flightId)
//        .orElseThrow(() -> new FlightNotFoundException(flightId));
//    flight.setCrewScheduleSynced(false);
//
//    CrewMember crewMember = crewMemberRepository.findById(request.crewMemberId())
//        .orElseThrow(() -> new CrewMemberNotFoundException(request.crewMemberId()));
//
//    CrewAssignment ca = new CrewAssignment();
//    ca.setFlight(flight);
//    ca.setCrewMember(crewMember);
//    ca.setCrewRole(request.role());
//    return CrewAssignmentResponse.from(crewAssignmentRepository.save(ca));
//  }

  // SLOW on purpose: shows the N+1 problem
  @Transactional(readOnly = true)
  public List<FlightWithCrewResponse> getAllWithCrewSlow() {
    return flightRepository.findAll().stream().map(FlightWithCrewResponse::from).toList();
  }

  // FAST: one query using JOIN FETCH
  @Transactional(readOnly = true)
  public List<FlightWithCrewResponse> getAllWithCrewFast() {
    return flightRepository.findAllWithCrew().stream().map(FlightWithCrewResponse::from).toList();
  }

//  @Transactional
//  public List<CrewAssignmentResponse> assignCrewBatch(Long flightId, AssignCrewBatchRequest request) {
//    Flight flight = flightRepository.findById(flightId)
//        .orElseThrow(() -> new FlightNotFoundException(flightId));
//    flight.setCrewScheduleSynced(false);
//
//    List<CrewAssignmentResponse> result = new ArrayList<>();
//    for (AssignCrewRequest item : request.assignCrewRequests()) {
//      CrewMember member = crewMemberRepository.findById(item.crewMemberId())
//          .orElseThrow(() -> new CrewMemberNotFoundException(item.crewMemberId()));
//
//      CrewAssignment ca = new CrewAssignment();
//      ca.setFlight(flight);
//      ca.setCrewMember(member);
//      ca.setCrewRole(item.role());
//      crewAssignmentRepository.save(ca);
//      result.add(CrewAssignmentResponse.from(ca));
//    }
//    return result;
//  }

  public List<CrewAssignmentResponse> assignCrewBatchBroken(Long flightId, AssignCrewBatchRequest request) {
    return assignCrewBatch(flightId, request);
  }

  @Transactional
  public FlightResponse updateStatus(Long id, UpdateStatusRequest request) {
    Flight flight = flightRepository.findById(id)
        .orElseThrow(() -> new FlightNotFoundException(id));

    if (!flight.getVersion().equals(request.version())) {
      throw new ObjectOptimisticLockingFailureException(Flight.class, id);  // someone changed it since you read it
    }

    flight.setStatus(request.status());
    if (request.status() == FlightStatus.CANCELLED) {
      String eventId = "flight-cancelled-" + id + "-v" + request.version();
      outboxWriter.add(KafkaTopicConfig.FLIGHT_CANCELLED, String.valueOf(id), eventId,
          new FlightCancelled(eventId, id, flight.getFlightNumber()));
    }

    return FlightResponse.fromFlight(flightRepository.saveAndFlush(flight));  // flush now so the new version is in the response
  }

  @Transactional
  public FlightResponse delaySlowly(Long id) {
    Flight flight = flightRepository.findByIdForUpdate(id)
        .orElseThrow(() -> new FlightNotFoundException(id));

    try {
      Thread.sleep(10000);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    flight.setStatus(FlightStatus.DELAYED);
    return FlightResponse.fromFlight(flight);
  }

  // No @Transactional here: the HTTP call must happen OUTSIDE any transaction
  public CrewAssignmentResponse assignCrew(Long flightId, AssignCrewRequest request) {
    CrewMemberDto member = crewClient.getCrewMember(request.crewMemberId());   // 1. HTTP, no DB connection held

    return transactionTemplate.execute(status -> {                             // 2. short DB transaction
      Flight flight = flightRepository.findById(flightId)
          .orElseThrow(() -> new FlightNotFoundException(flightId));

      CrewAssignment saved = crewAssignmentRepository.save(newAssignment(flight, member, request.role()));
      requestReservation(flight, saved);
      return CrewAssignmentResponse.from(saved);
    });
  }

  public List<CrewAssignmentResponse> assignCrewBatch(Long flightId, AssignCrewBatchRequest request) {
    // 1. Look up ALL crew members first. If one is missing, we fail before touching the database.
    List<CrewMemberDto> members = request.assignCrewRequests().stream()
        .map(item -> crewClient.getCrewMember(item.crewMemberId()))
        .toList();

    // 2. Then save everything in ONE transaction: all or nothing
    return transactionTemplate.execute(status -> {
      Flight flight = flightRepository.findById(flightId)
          .orElseThrow(() -> new FlightNotFoundException(flightId));
      flight.setCrewScheduleSynced(false);

      List<CrewAssignmentResponse> result = new ArrayList<>();
      for (int i = 0; i < members.size(); i++) {
        CrewAssignment saved = crewAssignmentRepository.save(newAssignment(flight, members.get(i),
            request.assignCrewRequests().get(i).role()));
        requestReservation(flight, saved);
        result.add(CrewAssignmentResponse.from(saved));
      }
      return result;
    });
  }

  private void requestReservation(Flight flight, CrewAssignment a) {
    String eventId = "assignment-requested-" + a.getId();
    outboxWriter.add(KafkaTopicConfig.CREW_ASSIGNMENT_REQUESTED, String.valueOf(a.getCrewMemberId()), eventId,
        new CrewAssignmentRequested(eventId, a.getId(), flight.getId(), flight.getFlightNumber(),
            flight.getDepartureTime(), a.getCrewMemberId()));
  }

  private CrewAssignment newAssignment(Flight flight, CrewMemberDto member, CrewRole role) {
    CrewAssignment a = new CrewAssignment();
    a.setFlight(flight);
    a.setCrewMemberId(member.id());
    a.setEmployeeNumber(member.employeeNumber());
    a.setCrewName(member.name());
    a.setCrewRole(role);
    return a;
  }
}
