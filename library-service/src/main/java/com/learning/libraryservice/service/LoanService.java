package com.learning.libraryservice.service;

import com.learning.libraryservice.dto.BorrowRequest;
import com.learning.libraryservice.dto.LoanResponse;
import com.learning.libraryservice.entity.Book;
import com.learning.libraryservice.entity.Loan;
import com.learning.libraryservice.entity.LoanStatus;
import com.learning.libraryservice.entity.Member;
import com.learning.libraryservice.entity.MemberStatus;
import com.learning.libraryservice.exception.BusinessRuleException;
import com.learning.libraryservice.exception.NotFoundException;
import com.learning.libraryservice.repository.BookRepository;
import com.learning.libraryservice.repository.LoanRepository;
import com.learning.libraryservice.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class LoanService {

  static final int LOAN_DAYS = 14;

  private final LoanRepository loanRepository;
  private final MemberRepository memberRepository;
  private final BookRepository bookRepository;

  public LoanService(LoanRepository loanRepository,
                     MemberRepository memberRepository,
                     BookRepository bookRepository) {
    this.loanRepository = loanRepository;
    this.memberRepository = memberRepository;
    this.bookRepository = bookRepository;
  }

  /**
   * W3: one transaction - the loan INSERT and the book UPDATE commit together or not at all.
   */
  @Transactional
  public LoanResponse borrow(BorrowRequest request) {
    Member member = memberRepository.findById(request.memberId())
        .orElseThrow(() -> new NotFoundException("Member", request.memberId()));
    Book book = bookRepository.findById(request.bookId())
        .orElseThrow(() -> new NotFoundException("Book", request.bookId()));

    // TODO W3 rules - each broken rule: throw new BusinessRuleException("clear message")
    //  1. member status must be ACTIVE - done
    //  2. member has no OVERDUE loans
    //  3. member's ACTIVE loans < limit (STANDARD 3, PREMIUM 5) - where should the limit live? (hint: the enum)
    //  4. member has no ACTIVE loan of this same book
    //  5. book.getAvailableCopies() > 0  - done
    //  Use exists/count queries on LoanRepository for 2-4; don't load member.getLoans() just to count.
    //  Later (transactions phase): two requests borrow the last copy at the same moment - what happens?
    if (member.getStatus() != MemberStatus.ACTIVE) {
      throw new BusinessRuleException("Member should be active to borrow book");
    }

    var memberLoans = loanRepository.findByMemberIdAndStatusIn(request.memberId(),
        List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE));
    boolean overdueLoan = memberLoans.stream()
        .anyMatch(l -> l.getStatus() == LoanStatus.OVERDUE);

    boolean activeLoan = memberLoans.stream()
        .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
        .anyMatch(l -> l.getBook().getId().equals(request.bookId()));
    if (activeLoan || overdueLoan) {
      throw new BusinessRuleException("Member already borrowed book");
    }
    if (book.getAvailableCopies() <= 0) {
      throw new BusinessRuleException("No available copy for the book");
    }
    long activeLoans = memberLoans.stream()
        .filter(l -> l.getStatus() == LoanStatus.ACTIVE).count();
    if (activeLoans >= member.getMembershipType().getMaxActiveLoans()) {
      throw new BusinessRuleException("Loan limit reached");
    }

    Loan loan = new Loan();
    loan.setMember(member);
    loan.setBook(book);
    loan.setLoanDate(LocalDate.now());
    loan.setDueDate(loan.getLoanDate().plusDays(LOAN_DAYS));
    loan.setStatus(LoanStatus.ACTIVE);
    loan.setPenalty(BigDecimal.ZERO);

    book.setAvailableCopies(book.getAvailableCopies() - 1);   // managed entity: UPDATE at commit
    return LoanResponse.from(loanRepository.save(loan));
  }

  /**
   * W4
   */
  @Transactional
  public LoanResponse returnBook(Long loanId) {
    Loan loan = getLoan(loanId);

    // TODO W4 rule 1: only ACTIVE or OVERDUE loans can be returned -> otherwise BusinessRuleException.
    if (loan.getStatus() != LoanStatus.ACTIVE && loan.getStatus() != LoanStatus.OVERDUE) {
      throw new BusinessRuleException("Can't return books as no loan has been borrowed");
    }

    LocalDate today = LocalDate.now();
    loan.setReturnDate(today);
    loan.setStatus(LoanStatus.RETURNED);
    Book book = loan.getBook();                               // LAZY -> SELECT book here
    book.setAvailableCopies(book.getAvailableCopies() + 1);

    // TODO W4 rule 3: returned after dueDate -> penalty = 0.50 x days late
    //  (ChronoUnit.DAYS.between(dueDate, today); use BigDecimal, not double).
    // TODO W4 rule 4: member's total penalties over all loans > 10.00 -> member status SUSPENDED.
    //  Hint: a SUM query on LoanRepository. Does the SUM see the penalty you set above? (flush - JPA phase)
    long daysLate = ChronoUnit.DAYS.between(loan.getDueDate(), today);
    if (daysLate > 0) {
      loan.setPenalty(new BigDecimal("0.50").multiply(BigDecimal.valueOf(daysLate)));  // no double at all
    }
    if (loanRepository.totalPenalty(loan.getMember().getId()).compareTo(new BigDecimal("10.00")) > 0) {
      loan.getMember().setStatus(MemberStatus.SUSPENDED);   // managed entity: dirty checking, no extra service call
    }
    return LoanResponse.from(loan);
  }

  /**
   * W5
   */
  @Transactional
  public int markOverdueOld() {
    // TODO W5: every ACTIVE loan whose dueDate is before today -> OVERDUE; return how many changed.
    //  Write it the simple way first: find them (derived query), loop, set status (dirty checking).
    //  In the JPQL phase we replace it with ONE bulk UPDATE and compare the SQL.
    var overdue = loanRepository.findByStatusAndDueDateBefore(LoanStatus.ACTIVE, LocalDate.now());
    overdue.forEach(l -> l.setStatus(LoanStatus.OVERDUE));
    return overdue.size();
  }

  /** W5 / J4: one bulk UPDATE instead of load + loop. Needs a transaction (class default is readOnly!). */
  @Transactional
  public int markOverdue() {
    return loanRepository.markOverdue(LoanStatus.ACTIVE, LoanStatus.OVERDUE, LocalDate.now());
  }

  /** J4: bulk DELETE of returned loans older than N days. */
  @Transactional
  public int purgeReturnedLoans(int olderThanDays) {
    return loanRepository.deleteReturnedBefore(LoanStatus.RETURNED, LocalDate.now().minusDays(olderThanDays));
  }

  public LoanResponse findById(Long id) {
    return LoanResponse.from(getLoan(id));
  }

  /**
   * N+1 again: one SELECT per different book. Fixed in the JPQL phase.
   */
  public List<LoanResponse> findByMember(Long memberId) {
    if (!memberRepository.existsById(memberId)) {
      throw new NotFoundException("Member", memberId);
    }
    return loanRepository.findByMemberIdOrderByLoanDateDescIdDesc(memberId).stream()
        .map(LoanResponse::from)
        .toList();
  }

  private Loan getLoan(Long id) {
    return loanRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Loan", id));
  }
}
