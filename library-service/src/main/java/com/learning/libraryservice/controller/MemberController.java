package com.learning.libraryservice.controller;

import com.learning.libraryservice.dto.CreateMemberRequest;
import com.learning.libraryservice.dto.MemberResponse;
import com.learning.libraryservice.dto.UpdateMemberRequest;
import com.learning.libraryservice.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

  private final MemberService memberService;

  public MemberController(MemberService memberService) {
    this.memberService = memberService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MemberResponse create(@Valid @RequestBody CreateMemberRequest request) {
    return memberService.create(request);
  }

  @GetMapping
  public List<MemberResponse> findAll() {
    return memberService.findAll();
  }

  @GetMapping("/{id}")
  public MemberResponse findById(@PathVariable Long id) {
    return memberService.findById(id);
  }

  @PutMapping("/{id}")
  public MemberResponse update(@PathVariable Long id, @Valid @RequestBody UpdateMemberRequest request) {
    return memberService.update(id, request);
  }

  @PostMapping("/{id}/suspend")
  public MemberResponse suspend(@PathVariable Long id) {
    return memberService.suspend(id);
  }

  @PostMapping("/{id}/activate")
  public MemberResponse activate(@PathVariable Long id) {
    return memberService.activate(id);
  }
  // GET /api/members/{id}/loans lives in LoanController (it is about loans).
}
