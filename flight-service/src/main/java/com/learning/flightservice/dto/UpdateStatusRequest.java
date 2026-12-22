package com.learning.flightservice.dto;

import com.learning.flightservice.entity.FlightStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull FlightStatus status, @NotNull Long version) {}
