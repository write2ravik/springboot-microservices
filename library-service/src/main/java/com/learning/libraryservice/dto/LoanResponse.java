package com.learning.libraryservice.dto;

import com.learning.libraryservice.entity.Loan;
import com.learning.libraryservice.entity.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanResponse(
    Long id,
    Long memberId,
    String memberName,
    Long bookId,
    String bookTitle,
    LocalDate loanDate,
    LocalDate dueDate,
    LocalDate returnDate,
    LoanStatus status,
    BigDecimal penalty) {

  /** Call inside the transaction: member and book are LAZY. */
  public static LoanResponse from(Loan loan) {
    return new LoanResponse(
        loan.getId(),
        loan.getMember().getId(),
        loan.getMember().getName(),
        loan.getBook().getId(),
        loan.getBook().getTitle(),
        loan.getLoanDate(),
        loan.getDueDate(),
        loan.getReturnDate(),
        loan.getStatus(),
        loan.getPenalty());
  }
}
