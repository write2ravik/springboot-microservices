package com.learning.crewservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCrewMemberRequest(
    @NotBlank @Size(max = 20) String employeeNumber,
    @NotBlank String name) {
}