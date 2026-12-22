package com.learning.libraryservice.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateAuthorRequest(@NotBlank String name, String country, Integer birthYear) {}
