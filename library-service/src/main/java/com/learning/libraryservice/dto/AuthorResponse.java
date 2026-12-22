package com.learning.libraryservice.dto;

import com.learning.libraryservice.entity.Author;
import lombok.Builder;

@Builder
public record AuthorResponse(Long id, String name, String country, Integer birthYear) {

  public static AuthorResponse fromAuthor(Author author) {
    return new AuthorResponse(author.getId(), author.getName(),
        author.getCountry(), author.getBirthYear());
  }
}
