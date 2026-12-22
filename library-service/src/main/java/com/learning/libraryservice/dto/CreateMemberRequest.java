package com.learning.libraryservice.dto;

import com.learning.libraryservice.entity.MembershipType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// status and joinedOn are not here: the service sets them (ACTIVE, today).
public record CreateMemberRequest(
    @NotBlank String name,
    @NotBlank @Email String email,
    @NotNull MembershipType membershipType,
    @Valid AddressDto address) {
}
