package com.learning.crewservice.dto;

import com.learning.crewservice.entity.CrewMember;

public record CrewMemberResponse(Long id, String employeeNumber, String name) {

  public static CrewMemberResponse from(CrewMember m) {
    return new CrewMemberResponse(m.getId(), m.getEmployeeNumber(), m.getName());
  }
}