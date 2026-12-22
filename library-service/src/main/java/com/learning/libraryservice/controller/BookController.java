package com.learning.libraryservice.controller;

import com.learning.libraryservice.dto.BookListItem;
import com.learning.libraryservice.dto.BookResponse;
import com.learning.libraryservice.dto.BookWithCategories;
import com.learning.libraryservice.dto.CreateBookRequest;
import com.learning.libraryservice.dto.PageResponse;
import com.learning.libraryservice.dto.UpdateBookRequest;
import com.learning.libraryservice.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

  private final BookService bookService;

  public BookController(BookService bookService) {
    this.bookService = bookService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public BookResponse create(@Valid @RequestBody CreateBookRequest request) {
    return bookService.create(request);
  }

  @GetMapping
  public List<BookResponse> findAll() {
    return bookService.findAll();
  }

  @GetMapping("/withAuthorAndCategory")
  public List<BookResponse> findAllWithAuthorAndCategories() {
    return bookService.findAllWithAuthorAndCategories();
  }

  @GetMapping("/{id}")
  public BookResponse findById(@PathVariable Long id) {
    return bookService.findById(id);
  }

  @GetMapping("/author/{author}")
  public List<BookResponse> findByAuthor(@PathVariable String author) {
    return bookService.getBooksByAuthorName(author);
  }

  @PutMapping("/{id}")
  public BookResponse update(@PathVariable Long id, @Valid @RequestBody UpdateBookRequest request) {
    return bookService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    bookService.delete(id);
  }

  // BookController: Spring fills Pageable from ?page=0&size=3&sort=title,asc
  @GetMapping("/page")
  public PageResponse<BookListItem> page(@PageableDefault(size = 10, sort = "title") Pageable pageable) {
    return bookService.findPage(pageable);
  }

  // GET /api/books/search?q=murder
  @GetMapping("/search")
  public List<BookResponse> search(@RequestParam String q) {
    return bookService.searchByTitle(q);
  }

  // GET /api/books/with-categories
  @GetMapping("/with-categories")
  public List<BookWithCategories> withCategories() {
    return bookService.findWithCategoryNames();
  }
}
