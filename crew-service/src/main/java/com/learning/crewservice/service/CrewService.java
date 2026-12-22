package com.learning.crewservice.service;

import com.learning.crewservice.dto.CreateCrewMemberRequest;
import com.learning.crewservice.dto.CrewMemberResponse;
import com.learning.crewservice.entity.CrewMember;
import com.learning.crewservice.exception.CrewMemberNotFoundException;
import com.learning.crewservice.repository.CrewMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CrewService {

  private final CrewMemberRepository crewMemberRepository;

  public CrewService(CrewMemberRepository crewMemberRepository) {
    this.crewMemberRepository = crewMemberRepository;
  }

  @Transactional
  public CrewMemberResponse create(CreateCrewMemberRequest request) {
    CrewMember cm = new CrewMember();
    cm.setEmployeeNumber(request.employeeNumber());
    cm.setName(request.name());
    return CrewMemberResponse.from(crewMemberRepository.save(cm));
  }

  @Transactional(readOnly = true)
  public CrewMemberResponse getById(Long id) {
    return crewMemberRepository.findById(id)
        .map(CrewMemberResponse::from)
        .orElseThrow(() -> new CrewMemberNotFoundException(id));
  }

  @Transactional(readOnly = true)
  public List<CrewMemberResponse> getAll() {
    return crewMemberRepository.findAll().stream().map(CrewMemberResponse::from).toList();
  }
}
