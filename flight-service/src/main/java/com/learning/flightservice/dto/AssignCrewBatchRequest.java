package com.learning.flightservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record AssignCrewBatchRequest(@NotEmpty List<@Valid AssignCrewRequest> assignCrewRequests) {
}
