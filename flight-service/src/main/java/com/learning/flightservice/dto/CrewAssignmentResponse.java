package com.learning.flightservice.dto;

import com.learning.flightservice.entity.CrewAssignment;

public record CrewAssignmentResponse(Long assignmentId, String employeeNumber,
                                     String name, String role, String status) {

  public static CrewAssignmentResponse from(CrewAssignment a) {
    return new CrewAssignmentResponse(a.getId(),
        a.getEmployeeNumber(),
        a.getCrewName(),
        a.getCrewRole().name(),
        a.getStatus().name());
  }
}