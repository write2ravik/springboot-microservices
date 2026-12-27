package com.learning.flightservice.controller;

import com.learning.flightservice.dto.FlightResponse;
import com.learning.flightservice.entity.Flight;
import com.learning.flightservice.exception.FlightNotFoundException;
import com.learning.flightservice.service.FlightService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FlightController.class)
class FlightControllerTest {

  @Autowired
  MockMvc mockMvc;
  @MockitoBean
  FlightService flightService;   // Spring Boot 4: @MockitoBean, not @MockBean

  @Test
  void createFlight_valid_returns201() throws Exception {
    when(flightService.create(any())).thenReturn(new FlightResponse(
        1L, "FB101", "SOF", "LHR", LocalDateTime.of(2027, 1, 15, 10, 0), "SCHEDULED", 0L));

    mockMvc.perform(post("/api/flights")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"flightNumber":"FB101","origin":"SOF","destination":"LHR","departureTime":"2027-01-15T10:00:00"}
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.status").value("SCHEDULED"));
  }

  @Test
  void createFlight_invalidInput_returns400_andServiceIsNeverCalled() throws Exception {
    mockMvc.perform(post("/api/flights")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"flightNumber":"FB102","origin":"SOFIA","destination":"LHR","departureTime":"2020-01-01T10:00:00"}
                """))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(flightService);   // validation stopped it before the service
  }

  @Test
  void getFlight_missing_returns404WithProblemDetail() throws Exception {
    when(flightService.getById(99L)).thenThrow(new FlightNotFoundException(99L));

    mockMvc.perform(get("/api/flights/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.detail").value("Flight not found: 99"));
  }

  @Test
  void updateStatus_conflict_returns409() throws Exception {
    when(flightService.updateStatus(eq(1L), any()))
        .thenThrow(new ObjectOptimisticLockingFailureException(Flight.class, 1L));

    mockMvc.perform(patch("/api/flights/1/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"status":"CANCELLED","version":0}
                """))
        .andExpect(status().isConflict());
  }

  @Test
  void assignCrew_crewServiceDown_returns503() throws Exception {
    when(flightService.assignCrew(eq(1L), any()))
        .thenThrow(new ResourceAccessException("Connection refused"));

    mockMvc.perform(post("/api/flights/1/assign-crew")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                            {"crewMemberId":7,"role":"CAPTAIN"}
                            """))
        .andExpect(status().isServiceUnavailable());
  }
}