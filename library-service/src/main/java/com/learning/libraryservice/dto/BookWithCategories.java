package com.learning.libraryservice.dto;

/**
 * J4 - interface projection for a NATIVE query.
 * The SQL column aliases (id, title, categories) must match the getter names.
 */
public interface BookWithCategories {
  Long getId();
  String getTitle();
  String getCategories();   // e.g. "Classic, Fiction" - built by Postgres string_agg
}
