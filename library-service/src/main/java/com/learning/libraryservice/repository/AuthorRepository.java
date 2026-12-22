package com.learning.libraryservice.repository;

import com.learning.libraryservice.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

  Optional<Author> findByName(String name);

  // @Query("SELECT a FROM Author a LEFT JOIN a.books b WHERE b IS NULL")
  @Query("SELECT a FROM Author a WHERE a.books IS EMPTY")
  List<Author> findAuthorWithoutBooks();

  @Query("select distinct a from Author a join a.books b where b.deleted = false")
  List<Author> findAuthorWithBooks();

  @Query("select a from Author a left join fetch a.books b left join fetch b.categories")
  List<Author> findAllWithBooksAndCategories();
 }
