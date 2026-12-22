package com.learning.libraryservice.service;

import com.learning.libraryservice.dto.BookListItem;
import com.learning.libraryservice.dto.BookResponse;
import com.learning.libraryservice.dto.BookWithCategories;
import com.learning.libraryservice.dto.CreateBookRequest;
import com.learning.libraryservice.dto.PageResponse;
import com.learning.libraryservice.dto.TopBook;
import com.learning.libraryservice.dto.UpdateBookRequest;
import com.learning.libraryservice.entity.Author;
import com.learning.libraryservice.entity.Book;
import com.learning.libraryservice.entity.Category;
import com.learning.libraryservice.entity.LoanStatus;
import com.learning.libraryservice.exception.BusinessRuleException;
import com.learning.libraryservice.exception.NotFoundException;
import com.learning.libraryservice.repository.AuthorRepository;
import com.learning.libraryservice.repository.BookRepository;
import com.learning.libraryservice.repository.CategoryRepository;
import com.learning.libraryservice.repository.LoanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
public class BookService {

  private final BookRepository bookRepository;
  private final AuthorRepository authorRepository;
  private final CategoryRepository categoryRepository;
  private final LoanRepository loanRepository;

  public BookService(BookRepository bookRepository,
                     AuthorRepository authorRepository,
                     CategoryRepository categoryRepository,
                     LoanRepository loanRepository) {
    this.bookRepository = bookRepository;
    this.authorRepository = authorRepository;
    this.categoryRepository = categoryRepository;
    this.loanRepository = loanRepository;
  }

  @Transactional
  public BookResponse create(CreateBookRequest request) {
    // findById (not getReferenceById) so a wrong authorId gives a clear 404 instead of an FK error at commit.
    Author author = authorRepository.findById(request.authorId())
        .orElseThrow(() -> new NotFoundException("Author", request.authorId()));
    Set<Category> categories = loadCategories(request.categoryIds());

    // TODO W1: duplicate isbn -> BusinessRuleException (the unique constraint is the safety net).
    if (bookRepository.existsByIsbn(request.isbn())) {
      throw new BusinessRuleException("Books with given isbn " + request.isbn() + " already exists");
    }

    Book book = new Book();
    book.setIsbn(request.isbn());
    book.setTitle(request.title());
    book.setPublishedYear(request.publishedYear());
    book.setTotalCopies(request.totalCopies());
    book.setAvailableCopies(request.totalCopies());   // a new book has every copy on the shelf
    book.setAuthor(author);                           // owning side -> fills book.author_id
    book.getCategories().addAll(categories);          // owning side -> rows in book_category
    return BookResponse.from(bookRepository.save(book));
  }

  /**
   * N+1 ON PURPOSE: watch the log - 1 select for books, then selects per author and per book's categories. Fixed in the JPQL phase.
   */
  public List<BookResponse> findAll() {
    return bookRepository.findAllByDeletedFalse(Sort.by("title")).stream()
        .map(BookResponse::from)
        .toList();
  }

  public List<BookResponse> findAllWithAuthorAndCategories() {
    return bookRepository.findAllWithAuthorAndCategories().stream()
        .map(BookResponse::from)
        .toList();
  }

  public BookResponse findById(Long id) {
    return BookResponse.from(getBook(id));
  }

  @Transactional
  public BookResponse update(Long id, UpdateBookRequest request) {
    Book book = getBook(id);
    Set<Category> categories = loadCategories(request.categoryIds());

    // TODO W1: totalCopies may not go below the copies currently on loan (totalCopies - availableCopies) -> 409.
    // And availableCopies must change by the same difference as totalCopies, e.g. 5/2 -> total 7 => available 4.
    long onLoan = book.getTotalCopies() - book.getAvailableCopies();
    if (request.totalCopies() < onLoan) {
      throw new BusinessRuleException(onLoan + " copies are on loan; total can't be " + request.totalCopies());
    }
    book.setAvailableCopies(request.totalCopies() - onLoan);
    book.setTotalCopies(request.totalCopies());

    book.setTitle(request.title());
    book.setPublishedYear(request.publishedYear());
    // Modify the managed collection instead of replacing it: Hibernate compares it with its snapshot and
    // deletes/inserts only the changed book_category rows.
    book.getCategories().clear();
    book.getCategories().addAll(categories);

    // No save(): the book is managed, dirty checking writes the UPDATE at commit.
    return BookResponse.from(book);
  }

  @Transactional
  public void delete(Long id) {
    Book book = getBook(id);
    // TODO W2: a book with an ACTIVE or OVERDUE loan cannot be deleted -> BusinessRuleException.
    //  Hint: LoanRepository.existsByBookIdAndStatusIn(Long bookId, Collection<LoanStatus> statuses).
    //  Design question: RETURNED loans still point to this book (FK loan.book_id), so the delete will fail.
    //  Delete the history, or soft-delete the book (e.g. an "active" flag)? See the review notes.
    if (loanRepository.existsByBookIdAndStatusIn(book.getId(),
        List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE))) {
      throw new BusinessRuleException("Book already loaned");
    }
    book.setDeleted(true);
  }

  public List<BookResponse> getBooksByAuthorName(String authorName) {
    return bookRepository.getBooksByAuthorName(authorName).
        stream().map(BookResponse::from)
        .toList();
  }

  private Book getBook(Long id) {
    return bookRepository.findByIdAndDeletedFalse(id)
        .orElseThrow(() -> new NotFoundException("Book", id));
  }

  /**
   * Loads all categories in one query; 404 listing the ids that don't exist.
   */
  private Set<Category> loadCategories(Set<Long> ids) {
    List<Category> found = categoryRepository.findAllById(ids);

    if (found.size() != ids.size()) {
      Set<Long> foundIds = found.stream().map(Category::getId).collect(Collectors.toSet());
      Set<Long> missing = new HashSet<>(ids);
      missing.removeAll(foundIds);
      throw new NotFoundException("Category", missing);
    }
    return new HashSet<>(found);
  }

  public PageResponse<BookListItem> findPage(Pageable pageable) {
    Sort sort = pageable.getSort().and(Sort.by("id"));
    PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    return PageResponse.from(bookRepository.findPage(pageRequest));
  }

  public List<BookResponse> searchByTitle(String q) {
    return bookRepository.searchByTitle(q).stream().map(BookResponse::from).toList();
  }

  public List<BookWithCategories> findWithCategoryNames() {
    return bookRepository.findBooksWithCategoryNames();
  }

  public List<TopBook> topBooks(int limit) {
    return bookRepository.findTopBooks(limit);
  }
}
