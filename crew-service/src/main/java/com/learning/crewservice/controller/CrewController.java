package com.learning.crewservice.controller;

import com.learning.crewservice.dto.CreateCrewMemberRequest;
import com.learning.crewservice.dto.CrewMemberResponse;
import com.learning.crewservice.schedule.CrewScheduleRepository;
import com.learning.crewservice.service.CrewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/crew")
public class CrewController {

  private final CrewService crewService;
  private final CrewScheduleRepository crewScheduleRepository;

  public CrewController(CrewService crewService,
                        CrewScheduleRepository crewScheduleRepository) {
    this.crewService = crewService;
    this.crewScheduleRepository = crewScheduleRepository;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CrewMemberResponse create(@Valid @RequestBody CreateCrewMemberRequest request) {
    return crewService.create(request);
  }

  @GetMapping("/{id}")
  public CrewMemberResponse getById(@PathVariable Long id) {
    return crewService.getById(id);
  }

  @GetMapping
  public List<CrewMemberResponse> getAll() {
    return crewService.getAll();
  }

  @GetMapping("/{id}/schedule")
  public List<ScheduleItem> schedule(@PathVariable Long id) {
    return crewScheduleRepository.findByCrewMemberIdOrderByDepartureTimeAsc(id).stream()
        .map(e -> new ScheduleItem(e.getFlightId(), e.getFlightNumber(), e.getDepartureTime(), e.getRole()))
        .toList();
  }

  public record ScheduleItem(Long flightId, String flightNumber, LocalDateTime departureTime, String role) {
  }
}