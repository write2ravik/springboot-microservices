package com.learning.libraryservice.repository;

import com.learning.libraryservice.RepositoryTestBase;
import com.learning.libraryservice.entity.Author;
import com.learning.libraryservice.entity.Book;
import com.learning.libraryservice.entity.Loan;
import com.learning.libraryservice.entity.LoanStatus;
import com.learning.libraryservice.entity.Review;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.FlushModeType;
import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.hibernate.PersistentObjectException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Phase 3 - JPA internals, one test per concept.
 * Every test runs in its own transaction (rolled back at the end) = one persistence context.
 * "contains(x)" = is x MANAGED by the current persistence context?
 */
class JpaInternalsTest extends RepositoryTestBase {

  @Autowired
  AuthorRepository authorRepository;
  @Autowired
  BookRepository bookRepository;
  @Autowired
  MemberRepository memberRepository;
  @Autowired
  LoanRepository loanRepository;

  private boolean isManaged(Object entity) {
    return entityManager.getEntityManager().contains(entity);
  }

  private Book underTheYoke() {
    return bookRepository.findByTitle("Under the Yoke").orElseThrow();
  }

  // =====================================================================
  // 1. Entity states: TRANSIENT -> MANAGED -> DETACHED
  // =====================================================================

  @Test
  void states_transient_managed_detached() {
    Author author = new Author();
    author.setName("New Writer");
    assertThat(isManaged(author)).isFalse();          // TRANSIENT: plain Java object, Hibernate doesn't know it
    assertThat(author.getId()).isNull();

    authorRepository.save(author);                    // id == null -> Spring Data calls em.persist(author)
    assertThat(isManaged(author)).isTrue();           // MANAGED: the SAME object is now tracked
    assertThat(author.getId()).isNotNull();

    entityManager.detach(author);                                // or em.clear(), or the transaction ends
    assertThat(isManaged(author)).isFalse();          // DETACHED: has an id, but nobody tracks it
  }

  @Test
  void identity_insertRunsImmediately_notAtFlush() {
    startCounting();
    Author author = new Author();
    author.setName("Identity Writer");
    authorRepository.save(author);

    // IDENTITY: the database creates the id, so Hibernate must INSERT now to learn it.
    // (With SEQUENCE the INSERT would wait until flush - and could be batched.)
    assertThat(queryCount()).isEqualTo(1);
  }

  @Test
  void persist_onObjectWithId_isDetachedEntityError() {
    Author author = new Author();
    author.setId(999L);                               // has an id -> Hibernate assumes it was saved before
    author.setName("Has an id");

    assertThatThrownBy(() -> entityManager.getEntityManager().persist(author))
        .isInstanceOf(EntityExistsException.class)
        .hasRootCauseInstanceOf(PersistentObjectException.class);
  }

  // =====================================================================
  // 2. Persistence context = 1st-level cache + identity guarantee
  // =====================================================================

  @Test
  void firstLevelCache_sameRow_sameObject_oneSelect() {
    Long id = underTheYoke().getId();
    startCounting();                                  // clears the context

    Book first = bookRepository.findById(id).orElseThrow();
    Book second = bookRepository.findById(id).orElseThrow();

    assertThat(first).isSameAs(second);               // ONE object per row per persistence context
    assertThat(queryCount()).isEqualTo(1);            // second findById came from the cache
  }

  // =====================================================================
  // 3. Dirty checking: managed changes are saved, detached changes are not
  // =====================================================================

  @Test
  void dirtyChecking_managedChangeIsSaved_noSaveCall() {
    Book book = underTheYoke();
    book.setTitle("Under the Yoke (2nd ed.)");        // no save() anywhere
    entityManager.flush();                                       // dirty checking compares with the snapshot -> UPDATE
    entityManager.clear();

    assertThat(bookRepository.findById(book.getId()).orElseThrow().getTitle())
        .isEqualTo("Under the Yoke (2nd ed.)");
  }

  @Test
  void detachedChange_isNotSaved() {
    Book book = underTheYoke();
    entityManager.detach(book);
    book.setTitle("Changed while detached");
    entityManager.flush();                                       // nothing to flush: the book is not tracked
    entityManager.clear();

    assertThat(bookRepository.findById(book.getId()).orElseThrow().getTitle()).isEqualTo("Under the Yoke");
  }

  // =====================================================================
  // 4. merge: copies a detached object INTO a managed one
  // =====================================================================

  @Test
  void merge_returnsManagedCopy_argumentStaysDetached() {
    Book detached = underTheYoke();
    entityManager.clear();                                       // detached now
    detached.setTitle("Merged title");

    startCounting();
    Book merged = bookRepository.save(detached);      // id != null -> Spring Data calls em.merge(detached)
    entityManager.flush();

    assertThat(merged).isNotSameAs(detached);         // merge returns ANOTHER object
    assertThat(isManaged(merged)).isTrue();
    assertThat(isManaged(detached)).isFalse();        // the argument is still detached - keep using 'merged'!
    assertThat(queryCount()).isEqualTo(2);            // SELECT (load current row) + UPDATE
  }

  // =====================================================================
  // 5. Flush timing: AUTO flushes before a JPQL query, COMMIT doesn't
  // =====================================================================

  @Test
  void autoFlush_queryCanSeeUnflushedChange() {
    Loan loan = loanRepository.findByMemberEmailAndBookTitle("ravi@example.com", "Under the Yoke").orElseThrow();
    loan.setPenalty(new BigDecimal("5.00"));          // only in memory so far

    BigDecimal total = loanRepository.totalPenalty(loan.getMember().getId());

    assertThat(total).isEqualByComparingTo("8.00");   // 3.00 (seed) + 5.00: Hibernate flushed before the query
  }

  @Test
  void commitFlushMode_queryDoesNotSeeUnflushedChange() {
    entityManager.getEntityManager().setFlushMode(FlushModeType.COMMIT);
    Loan loan = loanRepository.findByMemberEmailAndBookTitle("ravi@example.com", "Under the Yoke").orElseThrow();
    loan.setPenalty(new BigDecimal("5.00"));

    BigDecimal total = loanRepository.totalPenalty(loan.getMember().getId());

    assertThat(total).isEqualByComparingTo("3.00");   // no flush before the query -> it read the old value
  }

  // =====================================================================
  // 6. Proxies: getReferenceById and LazyInitializationException
  // =====================================================================

  @Test
  void getReference_noSelectUntilAFieldIsRead() {
    Long id = underTheYoke().getId();
    startCounting();

    Book ref = bookRepository.getReferenceById(id);   // a PROXY, no SELECT
    assertThat(Hibernate.isInitialized(ref)).isFalse();
    assertThat(ref.getId()).isEqualTo(id);            // the proxy knows its id - still no SELECT
    assertThat(queryCount()).isZero();

    ref.getTitle();                                   // first real field -> Hibernate loads the row
    assertThat(Hibernate.isInitialized(ref)).isTrue();
    assertThat(queryCount()).isEqualTo(1);
  }

  @Test
  void getReference_setForeignKeyWithoutLoading() {
    Long memberId = memberRepository.findByEmail("peter@example.com").orElseThrow().getId();
    Long bookId = bookRepository.findByTitle("Jan Bibiyan").orElseThrow().getId();
    startCounting();

    Loan loan = new Loan();
    loan.setMember(memberRepository.getReferenceById(memberId));   // only the id is needed for member_id
    loan.setBook(bookRepository.getReferenceById(bookId));
    loan.setLoanDate(LocalDate.now());
    loan.setDueDate(LocalDate.now().plusDays(14));
    loan.setStatus(LoanStatus.ACTIVE);
    loan.setPenalty(BigDecimal.ZERO);
    loanRepository.save(loan);

    assertThat(queryCount()).isEqualTo(1);            // just the INSERT. findById would add 2 SELECTs.
  }

  @Test
  void lazyCollection_afterDetach_throwsLazyInitializationException() {
    Book book = underTheYoke();
    entityManager.clear();                                       // like the end of a transaction with open-in-view=false

    assertThat(Hibernate.isInitialized(book.getCategories())).isFalse();
    assertThatThrownBy(() -> book.getCategories().size())
        .isInstanceOf(LazyInitializationException.class);
  }

  // =====================================================================
  // 7. Cascade and orphanRemoval (Book -> Review is a parent -> child composition)
  // =====================================================================

  private Book newBookWithTwoReviews() {
    Author vazov = authorRepository.findByName("Ivan Vazov").orElseThrow();
    Book book = new Book();
    book.setIsbn("999-0000000001");
    book.setTitle("Cascade Test Book");
    book.setAuthor(vazov);
    book.setTotalCopies(1);
    book.setAvailableCopies(1);
    book.addReview(new Review(5, "Great"));
    book.addReview(new Review(3, "OK"));
    return book;
  }

  private long reviewCount(Long bookId) {
    return entityManager.getEntityManager()
        .createQuery("select count(r) from Review r where r.book.id = :id", Long.class)
        .setParameter("id", bookId)
        .getSingleResult();
  }

  @Test
  void cascadePersist_savingParentSavesChildren() {
    Book book = newBookWithTwoReviews();
    startCounting();

    bookRepository.save(book);                        // persist cascades to both reviews
    entityManager.flush();

    assertThat(queryCount()).isEqualTo(3);            // INSERT book + 2 x INSERT review - no reviewRepository needed
    assertThat(reviewCount(book.getId())).isEqualTo(2);
  }

  @Test
  void orphanRemoval_removingFromCollectionDeletesTheRow() {
    Book book = bookRepository.save(newBookWithTwoReviews());
    entityManager.flush();
    entityManager.clear();

    Book loaded = bookRepository.findById(book.getId()).orElseThrow();
    loaded.removeReview(loaded.getReviews().getFirst());   // just remove it from the list...
    entityManager.flush();                                            // ...Hibernate DELETEs the orphan row

    assertThat(reviewCount(book.getId())).isEqualTo(1);
  }

  @Test
  void cascadeRemove_deletingParentDeletesChildren() {
    Book book = bookRepository.save(newBookWithTwoReviews());
    entityManager.flush();
    entityManager.clear();

    bookRepository.delete(bookRepository.findById(book.getId()).orElseThrow());   // em.remove -> cascades REMOVE
    entityManager.flush();

    assertThat(reviewCount(book.getId())).isZero();
  }

  @Test
  void orphanRemoval_replacingTheCollectionFails() {
    Book book = bookRepository.save(newBookWithTwoReviews());
    entityManager.flush();
    entityManager.clear();

    Book loaded = bookRepository.findById(book.getId()).orElseThrow();
    loaded.setReviews(new ArrayList<>());             // replaces Hibernate's tracked collection

    assertThatThrownBy(() -> entityManager.flush())
        .hasStackTraceContaining("no longer referenced");   // use getReviews().clear() instead
  }
}
