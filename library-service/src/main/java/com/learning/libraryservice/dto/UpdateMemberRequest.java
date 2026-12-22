package com.learning.libraryservice.dto;

import com.learning.libraryservice.entity.MembershipType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// status is changed only through /suspend and /activate, never by a plain update.
public record UpdateMemberRequest(
    @NotBlank String name,
    @NotBlank @Email String email,
    @NotNull MembershipType membershipType,
    @Valid AddressDto address) {
}
