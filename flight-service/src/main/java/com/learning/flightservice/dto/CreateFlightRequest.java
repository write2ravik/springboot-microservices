package com.learning.flightservice.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateFlightRequest(@NotBlank @Size(max = 10) String flightNumber,
                                  @NotBlank @Size(min = 3, max = 3) String origin,
                                  @NotBlank @Size(min = 3, max = 3) String destination,
                                  @NotNull @Future LocalDateTime departureTime
) {
}