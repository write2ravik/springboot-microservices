package com.learning.libraryservice.repository;

import com.learning.libraryservice.entity.LoanStatus;
import com.learning.libraryservice.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
  boolean existsByEmail(String email);

  boolean existsByEmailAndIdNot(String email, Long id);

  Optional<Member> findByEmail(String email);

  @Query("SELECT DISTINCT m FROM Member m JOIN m.loans l WHERE l.status = :loanStatus")
  List<Member> memberWithLoan(@Param("loanStatus") LoanStatus loanStatus);
}
