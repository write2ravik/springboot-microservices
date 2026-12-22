package com.learning.libraryservice.dto;

import com.learning.libraryservice.entity.Book;
import com.learning.libraryservice.entity.Category;

import java.util.List;

public record BookResponse(
    Long id,
    String isbn,
    String title,
    Integer publishedYear,
    Long authorId,
    String authorName,
    List<String> categories,
    long totalCopies,
    long availableCopies) {

  /**
   * Must be called INSIDE the transaction (open-in-view is off):
   * getAuthor().getName() and getCategories() are LAZY and trigger a SELECT each.
   */
  public static BookResponse from(Book book) {
    return new BookResponse(
        book.getId(),
        book.getIsbn(),
        book.getTitle(),
        book.getPublishedYear(),
        book.getAuthor().getId(),
        book.getAuthor().getName(),
        book.getCategories().stream().map(Category::getCategoryName).sorted().toList(),
        book.getTotalCopies(),
        book.getAvailableCopies());
  }
}
