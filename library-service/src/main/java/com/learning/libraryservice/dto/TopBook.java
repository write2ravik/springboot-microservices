package com.learning.libraryservice.dto;

/** J4 - interface projection for the native "top books" report. count(...) is bigint in Postgres -> Long. */
public interface TopBook {
  String getTitle();
  Long getLoans();
}
