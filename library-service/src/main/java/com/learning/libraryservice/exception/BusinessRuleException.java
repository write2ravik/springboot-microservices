package com.learning.libraryservice.exception;

/** 409 - a business rule was broken (W2-W6 in the spec). Unchecked, so the transaction rolls back. */
public class BusinessRuleException extends RuntimeException {

  public BusinessRuleException(String message) {
    super(message);
  }
}
