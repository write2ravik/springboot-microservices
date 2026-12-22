package com.learning.libraryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.Set;

// The client sends ids, never entities: authorId + categoryIds are loaded and checked in the service.
public record CreateBookRequest(
    @NotBlank @Size(max = 20) String isbn,
    @NotBlank String title,
    Integer publishedYear,
    @NotNull Long authorId,
    @NotEmpty @Size(max = 3) Set<Long> categoryIds,
    @NotNull @PositiveOrZero Integer totalCopies) {
}
