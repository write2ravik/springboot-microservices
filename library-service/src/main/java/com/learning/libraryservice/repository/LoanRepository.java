package com.learning.libraryservice.repository;

import com.learning.libraryservice.entity.Loan;
import com.learning.libraryservice.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {

  List<Loan> findByMemberIdOrderByLoanDateDescIdDesc(Long memberId);

  boolean existsByBookIdAndStatusIn(Long bookId, List<LoanStatus> status);

  List<Loan> findByMemberIdAndStatusIn(Long memberId, List<LoanStatus> status);

  List<Loan> findByStatusAndDueDateBefore(LoanStatus status, LocalDate date);

  // LoanRepository - a JPQL aggregate; derived method names can't do SUM
  @Query("select coalesce(sum(l.penalty), 0) from Loan l where l.member.id = :memberId")
  BigDecimal totalPenalty(@Param("memberId") Long memberId);

  // Bulk UPDATE: one SQL statement, no entities loaded.
  // flushAutomatically: write pending changes BEFORE the update
  // clearAutomatically: empty the persistence context AFTER, so no stale entities remain
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update Loan l set l.status = :newStatus where l.status = :oldStatus and l.dueDate < :today")
  int markOverdue(@Param("oldStatus") LoanStatus oldStatus,
                  @Param("newStatus") LoanStatus newStatus,
                  @Param("today") LocalDate today);

  // Same update WITHOUT clearing - only for the stale-entity test
  @Modifying
  @Query("update Loan l set l.status = :newStatus where l.status = :oldStatus and l.dueDate < :today")
  int markOverdueNoClear(@Param("oldStatus") LoanStatus oldStatus,
                         @Param("newStatus") LoanStatus newStatus,
                         @Param("today") LocalDate today);

  // Bulk DELETE: one statement. No entity callbacks, no cascades.
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("delete from Loan l where l.status = :status and l.returnDate < :before")
  int deleteReturnedBefore(@Param("status") LoanStatus status, @Param("before") LocalDate before);

  // Derived delete - for comparison: loads every matching loan, then deletes them one by one
  long deleteByStatusAndReturnDateBefore(LoanStatus status, LocalDate before);

  // Helper for tests (property traversal: loan.member.email, loan.book.title)
  Optional<Loan> findByMemberEmailAndBookTitle(String email, String title);
}
