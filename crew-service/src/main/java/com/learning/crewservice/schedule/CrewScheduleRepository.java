package com.learning.crewservice.schedule;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CrewScheduleRepository extends JpaRepository<CrewScheduleEntry, Long> {

  boolean existsByEventId(String id);

  List<CrewScheduleEntry> findByCrewMemberIdOrderByDepartureTimeAsc(Long crewMemberId);
}
