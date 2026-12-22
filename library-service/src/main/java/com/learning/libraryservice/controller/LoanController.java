package com.learning.libraryservice.controller;

import com.learning.libraryservice.dto.BorrowRequest;
import com.learning.libraryservice.dto.LoanResponse;
import com.learning.libraryservice.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoanController {

  private final LoanService loanService;

  public LoanController(LoanService loanService) {
    this.loanService = loanService;
  }

  @PostMapping("/loans")
  @ResponseStatus(HttpStatus.CREATED)
  public LoanResponse borrow(@Valid @RequestBody BorrowRequest request) {
    return loanService.borrow(request);
  }

  @GetMapping("/loans/{id}")
  public LoanResponse findById(@PathVariable Long id) {
    return loanService.findById(id);
  }

  @PostMapping("/loans/{id}/return")
  public LoanResponse returnBook(@PathVariable Long id) {
    return loanService.returnBook(id);
  }

  @PostMapping("/loans/mark-overdue")
  public Map<String, Integer> markOverdue() {
    return Map.of("updated", loanService.markOverdue());
  }

  @GetMapping("/members/{memberId}/loans")
  public List<LoanResponse> findByMember(@PathVariable Long memberId) {
    return loanService.findByMember(memberId);
  }

  // DELETE /api/loans/returned?olderThanDays=30  ->  {"deleted": 2}
  @DeleteMapping("/loans/returned")
  public Map<String, Integer> purgeReturned(@RequestParam(defaultValue = "365") int olderThanDays) {
    return Map.of("deleted", loanService.purgeReturnedLoans(olderThanDays));
  }
}
