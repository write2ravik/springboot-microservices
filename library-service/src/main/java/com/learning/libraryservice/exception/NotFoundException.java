package com.learning.libraryservice.exception;

/**
 * 404 - one exception for every entity instead of AuthorNotFoundException, MemberNotFoundException, ...
 * Unchecked on purpose: Spring rolls back a transaction on RuntimeException by default (not on checked ones).
 */
public class NotFoundException extends RuntimeException {

  public NotFoundException(String resource, Object id) {
    super(resource + " not found: " + id);
  }
}
