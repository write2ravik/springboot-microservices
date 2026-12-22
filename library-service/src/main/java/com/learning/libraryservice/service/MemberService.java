package com.learning.libraryservice.service;

import com.learning.libraryservice.dto.AddressDto;
import com.learning.libraryservice.dto.CreateMemberRequest;
import com.learning.libraryservice.dto.MemberResponse;
import com.learning.libraryservice.dto.UpdateMemberRequest;
import com.learning.libraryservice.entity.Address;
import com.learning.libraryservice.entity.Member;
import com.learning.libraryservice.entity.MemberStatus;
import com.learning.libraryservice.entity.MembershipType;
import com.learning.libraryservice.exception.BusinessRuleException;
import com.learning.libraryservice.exception.NotFoundException;
import com.learning.libraryservice.repository.MemberRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MemberService {

  private final MemberRepository memberRepository;

  public MemberService(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  @Transactional
  public MemberResponse create(CreateMemberRequest request) {
    // TODO W1: duplicate email -> BusinessRuleException (unique constraint is the safety net).
    if (memberRepository.existsByEmail(request.email())) {
      throw new BusinessRuleException("Email already exists : " + request.email());
    }
    Member member = new Member();
    member.setName(request.name());
    member.setEmail(request.email());
    member.setMembershipType(request.membershipType());
    member.setStatus(MemberStatus.ACTIVE);
    member.setJoinedOn(LocalDate.now());
    member.setAddress(toAddress(request.address()));
    return MemberResponse.from(memberRepository.save(member));
  }

  public List<MemberResponse> findAll() {
    return memberRepository.findAll(Sort.by("name")).stream()
        .map(MemberResponse::from)
        .toList();
  }

  public MemberResponse findById(Long id) {
    return MemberResponse.from(getMember(id));
  }

  @Transactional
  public MemberResponse update(Long id, UpdateMemberRequest request) {
    // TODO W1: changing email to one another member already uses -> BusinessRuleException.
    // TODO (think): PREMIUM -> STANDARD while the member has 4 active loans? Allow, or 409?
    if (memberRepository.existsByEmailAndIdNot(request.email(), id)) {
      throw new BusinessRuleException("Email already exists : " + request.email());
    }
    Member member = getMember(id);
    if (member.getMembershipType() == MembershipType.PREMIUM
        && request.membershipType() == MembershipType.STANDARD) {
      throw new BusinessRuleException("Membership downgrade is not allowed!");
    }
    member.setName(request.name());
    member.setEmail(request.email());
    member.setMembershipType(request.membershipType());
    member.setAddress(toAddress(request.address()));
    return MemberResponse.from(member);   // dirty checking, no save()
  }

  @Transactional
  public MemberResponse suspend(Long id) {
    Member member = getMember(id);
    member.setStatus(MemberStatus.SUSPENDED);
    return MemberResponse.from(member);
  }

  @Transactional
  public MemberResponse activate(Long id) {
    Member member = getMember(id);
    // TODO (think): should a member with unpaid penalties above 10.00 (W4 rule 4) be re-activated? 409?
    member.setStatus(MemberStatus.ACTIVE);
    return MemberResponse.from(member);
  }

  // No delete: members are never deleted (spec W2), they are suspended - their loan history must stay.

  private Member getMember(Long id) {
    return memberRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Member", id));
  }

  private static Address toAddress(AddressDto dto) {
    return dto == null ? null : dto.toEntity();
  }
}
