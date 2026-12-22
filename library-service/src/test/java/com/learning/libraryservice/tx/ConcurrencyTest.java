package com.learning.libraryservice.tx;

import com.learning.libraryservice.entity.Book;
import com.learning.libraryservice.repository.AuthorRepository;
import com.learning.libraryservice.repository.BookRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 4 - T3. Two members borrow the LAST copy at the same moment.
 * Two threads = two transactions = two DB connections. Barriers/latches force the
 * dangerous order (both read before either writes), so the result is the same on every run.
 */
@SpringBootTest
@ActiveProfiles("test")
class ConcurrencyTest {

  @Autowired BookRepository bookRepository;
  @Autowired AuthorRepository authorRepository;
  @Autowired TransactionTemplate tx;
  @Autowired PlatformTransactionManager txManager;

  private Long bookId;

  @BeforeEach
  void createBookWithOneCopy() {
    bookId = tx.execute(s -> {
      Book book = new Book();
      book.setIsbn("tx-" + System.nanoTime());
      book.setTitle("Concurrency Test Book");
      book.setAuthor(authorRepository.findByName("Ivan Vazov").orElseThrow());
      book.setTotalCopies(1);
      book.setAvailableCopies(1);
      return bookRepository.save(book).getId();
    });
  }

  @AfterEach
  void deleteBook() {
    tx.executeWithoutResult(s -> bookRepository.deleteById(bookId));
  }

  private long availableCopies() {
    return tx.execute(s -> bookRepository.findAvailableCopies(bookId));
  }

  // ------------------------------------------------------------------
  // 1. No protection: read-check-write in Java -> LOST UPDATE
  // ------------------------------------------------------------------
  @Test
  void readCheckWrite_withoutLocking_bothBorrowTheLastCopy() throws Exception {
    CyclicBarrier bothHaveRead = new CyclicBarrier(2);
    List<String> borrowed = Collections.synchronizedList(new ArrayList<>());

    Callable<Void> borrow = () -> {
      tx.executeWithoutResult(s -> {
        long available = bookRepository.findAvailableCopies(bookId);   // both read 1
        await(bothHaveRead);
        if (available > 0) {                                             // both pass the check
          bookRepository.setAvailableCopies(bookId, available - 1);      // both write 0
          borrowed.add(Thread.currentThread().getName());
        }
      });
      return null;
    };

    assertThat(runConcurrently(borrow, borrow)).isEmpty();
    assertThat(borrowed).hasSize(2);           // TWO loans for ONE copy - the bug
    assertThat(availableCopies()).isZero();    // and the count says 0, not -1: one update was LOST
  }

  // ------------------------------------------------------------------
  // 2. Optimistic locking (@Version): the second writer fails
  // ------------------------------------------------------------------
  @Test
  void optimisticLocking_secondWriterFails() throws Exception {
    CyclicBarrier bothHaveRead = new CyclicBarrier(2);

    Callable<Void> borrow = () -> {
      tx.executeWithoutResult(s -> {
        Book book = bookRepository.findById(bookId).orElseThrow();   // both read version 0
        await(bothHaveRead);
        book.setAvailableCopies(book.getAvailableCopies() - 1);      // at commit: UPDATE ... WHERE id=? AND version=0
      });
      return null;
    };

    List<Throwable> errors = runConcurrently(borrow, borrow);
    assertThat(errors).hasSize(1);
    assertThat(errors.getFirst()).isInstanceOf(OptimisticLockingFailureException.class);
    assertThat(availableCopies()).isZero();
  }

  // ------------------------------------------------------------------
  // 3. Pessimistic locking (SELECT ... FOR UPDATE): the second reader WAITS
  // ------------------------------------------------------------------
  @Test
  void pessimisticLock_secondReaderWaits_thenSeesNoCopy() throws Exception {
    CountDownLatch aHasLock = new CountDownLatch(1);
    AtomicLong bSaw = new AtomicLong(-1);
    AtomicLong bWaitedMs = new AtomicLong();

    Callable<Void> a = () -> {
      tx.executeWithoutResult(s -> {
        Book book = bookRepository.findByIdForUpdate(bookId).orElseThrow();   // row locked
        aHasLock.countDown();
        sleep(500);                                                           // B is blocked meanwhile
        book.setAvailableCopies(book.getAvailableCopies() - 1);
      });                                                                     // commit releases the lock
      return null;
    };
    Callable<Void> b = () -> {
      aHasLock.await();
      long start = System.nanoTime();
      tx.executeWithoutResult(s -> {
        Book book = bookRepository.findByIdForUpdate(bookId).orElseThrow();   // waits for A's commit
        bWaitedMs.set((System.nanoTime() - start) / 1_000_000);
        bSaw.set(book.getAvailableCopies());
      });
      return null;
    };

    assertThat(runConcurrently(a, b)).isEmpty();
    assertThat(bSaw.get()).isZero();                 // B read AFTER A's commit -> the rule check would refuse
    assertThat(bWaitedMs.get()).isGreaterThan(300);  // B was blocked by A's row lock
  }

  // ------------------------------------------------------------------
  // 4. Atomic conditional UPDATE: the database decides, no Java check
  // ------------------------------------------------------------------
  @Test
  void atomicConditionalUpdate_exactlyOneWins() throws Exception {
    CyclicBarrier together = new CyclicBarrier(2);
    List<Integer> rowsUpdated = Collections.synchronizedList(new ArrayList<>());

    Callable<Void> borrow = () -> {
      await(together);
      rowsUpdated.add(tx.execute(s -> bookRepository.decrementIfAvailable(bookId)));
      return null;
    };

    assertThat(runConcurrently(borrow, borrow)).isEmpty();
    assertThat(rowsUpdated).containsExactlyInAnyOrder(1, 0);   // 1 = got the copy, 0 = refused
    assertThat(availableCopies()).isZero();
  }

  // ------------------------------------------------------------------
  // 5. Isolation REPEATABLE READ (Postgres): test 1 again, now the DB refuses
  // ------------------------------------------------------------------
  @Test
  void repeatableRead_postgresRejectsTheSecondUpdate() throws Exception {
    TransactionTemplate repeatableRead = new TransactionTemplate(txManager);
    repeatableRead.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
    CyclicBarrier bothHaveRead = new CyclicBarrier(2);

    Callable<Void> borrow = () -> {
      repeatableRead.executeWithoutResult(s -> {
        long available = bookRepository.findAvailableCopies(bookId);
        await(bothHaveRead);
        if (available > 0) {
          bookRepository.setAvailableCopies(bookId, available - 1);
        }
      });
      return null;
    };

    List<Throwable> errors = runConcurrently(borrow, borrow);
    assertThat(errors).hasSize(1);
    assertThat(errors.getFirst()).hasStackTraceContaining("could not serialize access");
    assertThat(availableCopies()).isZero();
  }

  // ------------------------------------------------------------------ helpers

  private static List<Throwable> runConcurrently(Callable<?> first, Callable<?> second) throws InterruptedException {
    ExecutorService pool = Executors.newFixedThreadPool(2);
    try {
      List<Future<?>> futures = new ArrayList<>();
      futures.add(pool.submit(first));
      futures.add(pool.submit(second));
      List<Throwable> errors = new ArrayList<>();
      for (Future<?> future : futures) {
        try {
          future.get(15, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
          errors.add(e.getCause());
        } catch (java.util.concurrent.TimeoutException e) {
          errors.add(e);
        }
      }
      return errors;
    } finally {
      pool.shutdownNow();
    }
  }

  private static void await(CyclicBarrier barrier) {
    try {
      barrier.await(10, TimeUnit.SECONDS);
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  private static void sleep(long ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
