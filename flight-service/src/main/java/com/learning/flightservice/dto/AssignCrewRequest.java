package com.learning.flightservice.dto;

import com.learning.flightservice.entity.CrewRole;
import jakarta.validation.constraints.NotNull;

public record AssignCrewRequest(@NotNull Long crewMemberId, @NotNull CrewRole role) {}