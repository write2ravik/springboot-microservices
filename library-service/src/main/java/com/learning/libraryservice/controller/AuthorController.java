package com.learning.libraryservice.controller;

import com.learning.libraryservice.dto.AuthorResponse;
import com.learning.libraryservice.dto.CreateAuthorRequest;
import com.learning.libraryservice.dto.UpdateAuthorRequest;
import com.learning.libraryservice.service.AuthorService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/authors")
public class AuthorController {

  private final AuthorService authorService;

  public AuthorController(AuthorService authorService) {
    this.authorService = authorService;
  }

  @GetMapping
  public List<AuthorResponse> getAuthors() {
    return authorService.findAll();
  }

  @GetMapping("/{id}")
  public AuthorResponse getAuthor(@PathVariable Long id) {
    return authorService.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public AuthorResponse createAuthor(@Valid @RequestBody CreateAuthorRequest request) {
    return authorService.save(request);
  }

  @PutMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public AuthorResponse updateAuthor(@PathVariable Long id,
                                     @Valid @RequestBody UpdateAuthorRequest request) {
    return authorService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteAuthor(@PathVariable Long id) {
    authorService.delete(id);
  }
}
