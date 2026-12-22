package com.learning.libraryservice.repository;

import com.learning.libraryservice.dto.BookListItem;
import com.learning.libraryservice.dto.BookWithCategories;
import com.learning.libraryservice.dto.TopBook;
import com.learning.libraryservice.entity.Book;
import com.learning.libraryservice.projection.BookSummary;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

  // Used by AuthorService.delete (W2):
  // "select ... where author_id = ? limit 1" instead of loading all books.
  boolean existsByAuthorId(Long authorId);

  boolean existsByCategoriesId(Long categoryId);

  boolean existsByIsbn(String isbn);

  Optional<Book> findByTitle(String title);

  Optional<Book> findByIdAndDeletedFalse(Long bookId);

  // @EntityGraph(attributePaths = {"author", "categories"})
  List<Book> findAllByDeletedFalse(Sort sort);

  @Query("select b from Book b JOIN b.author a where a.name = :authorName and b.deleted = false")
  List<Book> getBooksByAuthorName(@Param("authorName") String authorName);

  @Query("""
      select b from Book b join b.categories c
      where c.categoryName = :category and b.deleted = false and b.availableCopies > 0
      order by b.title""")
  List<Book> getBooksByCategory(@Param("category") String category);

  @Query("""
      select c.categoryName,
             (select count(b) from Book b join b.categories bc where bc = c and b.deleted = false)
      from Category c
      order by c.categoryName""")
  List<Object[]> getCategoriesCountWithOutJoin();

  @Query("""
      select b from Book b
      join fetch b.author
      left join fetch b.categories
      where b.deleted = false
      order by b.title""")
  List<Book> findAllWithAuthorAndCategories();

  @Query("select b.id from Book b where b.deleted = false")
  Page<Long> findIdPage(Pageable pageable);          // real LIMIT/OFFSET + count query

  @Query("""
      select b from Book b join fetch b.author left join fetch b.categories
      where b.id in :ids order by b.title""")
  List<Book> findWithDetailsByIdIn(@Param("ids") List<Long> ids);

  List<BookSummary> findByDeletedFalseOrderByTitle();   // to be used for projection

  @Query(value = """
      select new com.learning.libraryservice.dto.BookListItem(b.id, b.title, a.name, b.availableCopies) 
      from Book b join b.author a where b.deleted = false""",
      countQuery = "select count(b) from Book b where b.deleted = false")
  Page<BookListItem> findPage(Pageable pageable);

  // Native query returning entities. ilike = case-insensitive LIKE (Postgres only)
  @Query(value = """
      select * from book
      where deleted = false and title ilike concat('%', :q, '%')
      order by title""", nativeQuery = true)
  List<Book> searchByTitle(@Param("q") String q);

  // Native + interface projection: string_agg puts all category names in ONE column
  @Query(value = """
      select b.id as id, b.title as title,
             string_agg(c.category_name, ', ' order by c.category_name) as categories
      from book b
      join book_category bc on bc.book_id = b.id
      join category c on c.id = bc.category_id
      where b.deleted = false
      group by b.id, b.title
      order by b.title""", nativeQuery = true)
  List<BookWithCategories> findBooksWithCategoryNames();

  // Native report with LIMIT as a parameter
  @Query(value = """
      select b.title as title, count(l.id) as loans
      from book b
      left join loan l on l.book_id = b.id
      where b.deleted = false
      group by b.id, b.title
      order by loans desc, b.title
      limit :limit""", nativeQuery = true)
  List<TopBook> findTopBooks(@Param("limit") int limit);

  @Query("select b.availableCopies from Book b where b.id = :id")
  long findAvailableCopies(@Param("id") Long id);

  // Writes an ABSOLUTE value with no version check - what any read-modify-write without locking does
  @Modifying
  @Query("update Book b set b.availableCopies = :value where b.id = :id")
  int setAvailableCopies(@Param("id") Long id, @Param("value") long value);

  // Pessimistic lock: SELECT ... FOR UPDATE - other transactions wanting this row wait until we commit
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select b from Book b where b.id = :id")
  Optional<Book> findByIdForUpdate(@Param("id") Long id);

  // Atomic conditional update: the check and the change happen in ONE statement in the database
  @Modifying
  @Query("update Book b set b.availableCopies = b.availableCopies - 1 where b.id = :id and b.availableCopies > 0")
  int decrementIfAvailable(@Param("id") Long id);
}
