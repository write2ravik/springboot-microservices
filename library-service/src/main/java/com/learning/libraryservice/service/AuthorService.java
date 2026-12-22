package com.learning.libraryservice.service;

import com.learning.libraryservice.dto.AuthorResponse;
import com.learning.libraryservice.dto.CreateAuthorRequest;
import com.learning.libraryservice.dto.UpdateAuthorRequest;
import com.learning.libraryservice.entity.Author;
import com.learning.libraryservice.exception.BusinessRuleException;
import com.learning.libraryservice.exception.NotFoundException;
import com.learning.libraryservice.repository.AuthorRepository;
import com.learning.libraryservice.repository.BookRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AuthorService {

  private final AuthorRepository authorRepository;
  private final BookRepository bookRepository;

  public AuthorService(AuthorRepository authorRepository,
                       BookRepository bookRepository) {
    this.authorRepository = authorRepository;
    this.bookRepository = bookRepository;
  }

  @Transactional
  public AuthorResponse save(CreateAuthorRequest author) {
    Author authorEntity = new Author();
    authorEntity.setName(author.name());
    authorEntity.setCountry(author.country());
    authorEntity.setBirthYear(author.birthYear());
    return AuthorResponse.fromAuthor(authorRepository.save(authorEntity));
  }

  @Transactional(readOnly = true)
  public List<AuthorResponse> findAll() {
    return authorRepository.findAll().stream()
        .map(AuthorResponse::fromAuthor)
        .toList();
  }

  @Transactional(readOnly = true)
  public AuthorResponse findById(Long id) {
    return authorRepository.findById(id)
        .map(AuthorResponse::fromAuthor)
        .orElseThrow(() -> new NotFoundException("Author", id));
  }

  @Transactional
  public AuthorResponse update(Long id, UpdateAuthorRequest author) {
    var authorEntity = authorRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Author", id));

    authorEntity.setName(author.name());
    authorEntity.setCountry(author.country());
    authorEntity.setBirthYear(author.birthYear());
    return AuthorResponse.fromAuthor(authorEntity);
  }

  @Transactional
  public void delete(Long id) {
    var author = authorRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Author", id));

    if (bookRepository.existsByAuthorId(id)) {
      throw new BusinessRuleException("There are books with this author");
    }
    authorRepository.delete(author);
  }
}
