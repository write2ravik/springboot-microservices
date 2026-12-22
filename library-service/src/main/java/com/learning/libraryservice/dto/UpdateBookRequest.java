package com.learning.libraryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.Set;

// No id (it comes from the path), no isbn and no authorId: they identify the book and don't change.
public record UpdateBookRequest(
    @NotBlank String title,
    Integer publishedYear,
    @NotEmpty @Size(max = 3) Set<Long> categoryIds,
    @NotNull @PositiveOrZero Integer totalCopies) {
}
