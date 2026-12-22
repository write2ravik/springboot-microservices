package com.learning.libraryservice.dto;

import com.learning.libraryservice.entity.Member;
import com.learning.libraryservice.entity.MemberStatus;
import com.learning.libraryservice.entity.MembershipType;

import java.time.LocalDate;

// No loans list here: a member's loans have their own endpoint (GET /api/members/{id}/loans).
public record MemberResponse(
    Long id,
    String name,
    String email,
    MembershipType membershipType,
    MemberStatus status,
    LocalDate joinedOn,
    AddressDto address) {

  public static MemberResponse from(Member member) {
    return new MemberResponse(
        member.getId(),
        member.getName(),
        member.getEmail(),
        member.getMembershipType(),
        member.getStatus(),
        member.getJoinedOn(),
        AddressDto.from(member.getAddress()));
  }
}
