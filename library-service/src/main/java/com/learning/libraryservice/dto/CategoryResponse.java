package com.learning.libraryservice.dto;

import com.learning.libraryservice.entity.Category;

public record CategoryResponse(Long id, String name) {

  public static CategoryResponse from(Category category) {
    return new CategoryResponse(category.getId(), category.getCategoryName());
  }
}
