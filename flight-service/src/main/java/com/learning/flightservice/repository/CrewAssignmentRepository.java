package com.learning.flightservice.repository;

import com.learning.flightservice.entity.CrewAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CrewAssignmentRepository extends JpaRepository<CrewAssignment, Long> {
}
