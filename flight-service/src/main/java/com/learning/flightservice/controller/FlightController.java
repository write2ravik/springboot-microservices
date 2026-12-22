package com.learning.flightservice.controller;

import com.learning.flightservice.dto.AssignCrewBatchRequest;
import com.learning.flightservice.dto.AssignCrewRequest;
import com.learning.flightservice.dto.CreateFlightRequest;
import com.learning.flightservice.dto.CrewAssignmentResponse;
import com.learning.flightservice.dto.FlightResponse;
import com.learning.flightservice.dto.FlightWithCrewResponse;
import com.learning.flightservice.dto.UpdateStatusRequest;
import com.learning.flightservice.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

  private final FlightService flightService;

  public FlightController(FlightService flightService) {
    this.flightService = flightService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public FlightResponse create(@Valid @RequestBody CreateFlightRequest request) {
    return flightService.create(request);
  }

  @GetMapping("/{id}")
  public FlightResponse getById(@PathVariable Long id) {
    return flightService.getById(id);
  }

  @GetMapping
  public List<FlightResponse> getAll() {
    return flightService.getAll();
  }

  @PostMapping("/{id}/crew")
  @ResponseStatus(HttpStatus.CREATED)
  public CrewAssignmentResponse create(@PathVariable Long id,
                                       @Valid @RequestBody AssignCrewRequest request) {
    return flightService.assignCrew(id, request);
  }

  @GetMapping("/with-crew/slow")
  public List<FlightWithCrewResponse> withCrewSlow() {
    return flightService.getAllWithCrewSlow();
  }

  @GetMapping("/with-crew/fast")
  public List<FlightWithCrewResponse> withCrewFast() {
    return flightService.getAllWithCrewFast();
  }

  @PostMapping("/{id}/crew/batch")
  @ResponseStatus(HttpStatus.CREATED)
  public List<CrewAssignmentResponse> assignCrewBatch(@PathVariable Long id,
                                                      @Valid @RequestBody AssignCrewBatchRequest request) {
    return flightService.assignCrewBatch(id, request);
  }

  @PostMapping("/{id}/crew/batch-broken")
  @ResponseStatus(HttpStatus.CREATED)
  public List<CrewAssignmentResponse> assignCrewBatchBroken(@PathVariable Long id,
                                                            @Valid @RequestBody AssignCrewBatchRequest request) {
    return flightService.assignCrewBatchBroken(id, request);
  }

  @PatchMapping("/{id}/status")
  public FlightResponse updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody UpdateStatusRequest request) {
    return flightService.updateStatus(id, request);
  }

  @PostMapping("/{id}/delay-slow")
  public FlightResponse delaySlowly(@PathVariable Long id) {
    return flightService.delaySlowly(id);
  }
}
