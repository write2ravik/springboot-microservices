package com.learning.libraryservice.projection;

import java.util.List;

public interface BookSummary {

  Long getId();

  String getTitle();

  long getAvailableCopies();

  // List<BookSummary> findByDeletedFalseOrderByTitle();
}
