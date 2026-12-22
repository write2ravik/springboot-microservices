package com.learning.libraryservice.controller;

import com.learning.libraryservice.dto.TopBook;
import com.learning.libraryservice.service.BookService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** J4 - reports backed by native queries. */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

  private final BookService bookService;

  public ReportController(BookService bookService) {
    this.bookService = bookService;
  }

  // GET /api/reports/top-books?limit=2
  @GetMapping("/top-books")
  public List<TopBook> topBooks(@RequestParam(defaultValue = "5") int limit) {
    return bookService.topBooks(limit);
  }
}
