package com.learning.libraryservice.repository;

import com.learning.libraryservice.RepositoryTestBase;
import com.learning.libraryservice.dto.BookListItem;
import com.learning.libraryservice.dto.CategoryCount;
import com.learning.libraryservice.entity.Book;
import com.learning.libraryservice.projection.BookSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
class BookRepositoryTest extends RepositoryTestBase {

  @Autowired
  BookRepository bookRepository;
  @Autowired
  CategoryRepository categoryRepository;

  @Test
    // Exercise 1
  void summaryProjection_returnsAllBooks_inOneQuery() {
    startCounting();
    List<BookSummary> books = bookRepository.findByDeletedFalseOrderByTitle();

    assertThat(books).hasSize(8);
    assertThat(books.getFirst().getTitle()).isEqualTo("And Then There Were None");
    assertThat(queryCount()).isEqualTo(1);
    // then check the SQL in the output: only 3 columns selected?
  }

  @Test
    // Exercise 2
  void categoryCount_includesEmptyCategory() {
    List<CategoryCount> counts = categoryRepository.countBooksPerCategory();

    assertThat(counts).hasSize(6)
        .contains(new CategoryCount("History", 0L), new CategoryCount("Fiction", 6L));
  }

  @Test
    // J2 as a regression test: proves the N+1 exists
  void lazyList_hasNPlusOne() {
    startCounting();
    List<Book> books = bookRepository.findAllByDeletedFalse(Sort.by("title"));
    books.forEach(b -> {
      b.getAuthor().getName();
      b.getCategories().size();
    });  // what BookResponse.from() does

    assertThat(queryCount()).isEqualTo(13);
  }

  @Test
    // Exercise 4 (the query part)
  void page_returnsFirstThreeByTitle() {
    Page<BookListItem> page = bookRepository.findPage(PageRequest.of(0, 3, Sort.by("title")));

    assertThat(page.getContent()).extracting(BookListItem::title)
        .containsExactly("And Then There Were None", "Animal Farm", "Epic of the Forgotten");
    assertThat(page.getTotalElements()).isEqualTo(8);
    assertThat(page.getTotalPages()).isEqualTo(3);
  }
}