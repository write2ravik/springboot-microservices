package com.learning.flightservice.controller;

import com.learning.flightservice.dto.*;
import com.learning.flightservice.service.FlightService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private static final Logger log = LoggerFactory.getLogger(FlightService.class);
    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlightResponse create(@Valid @RequestBody CreateFlightRequest request) {
        var saved = flightService.create(request);
        log.info("Created flight {} ({} -> {})", saved.flightNumber(), saved.origin(), saved.destination());
        return saved;
    }

    @GetMapping("/{id}")
    public FlightResponse getById(@PathVariable Long id) {
        return flightService.getById(id);
    }

    @GetMapping
    public List<FlightResponse> getAll() {
        return flightService.getAll();
    }

    @PostMapping("/{id}/assign-crew")
    @ResponseStatus(HttpStatus.CREATED)
    public CrewAssignmentResponse assignCrew(@PathVariable Long id,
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
