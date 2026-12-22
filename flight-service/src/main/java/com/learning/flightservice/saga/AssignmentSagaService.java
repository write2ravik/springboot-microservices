package com.learning.flightservice.saga;

import com.learning.flightservice.entity.AssignmentStatus;
import com.learning.flightservice.entity.CrewAssignment;
import com.learning.flightservice.event.CrewReservationResult;
import com.learning.flightservice.repository.CrewAssignmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AssignmentSagaService {

  private final CrewAssignmentRepository crewAssignmentRepository;

  public AssignmentSagaService(CrewAssignmentRepository crewAssignmentRepository) {
    this.crewAssignmentRepository = crewAssignmentRepository;
  }

  @Transactional
  public void onReservationResult(CrewReservationResult result) {
    CrewAssignment a = crewAssignmentRepository.findById(result.assignmentId())
        .orElse(null);

    if (a == null) {
      log.warn("SAGA: unknown assignment {}, ignoring", result.assignmentId());
      return;
    }

    if (a.getStatus() != AssignmentStatus.PENDING) {             // idempotent: already decided
      log.info("SAGA: assignment {} already {}, ignoring duplicate", a.getId(), a.getStatus());
      return;
    }

    if (result.reserved()) {
      a.setStatus(AssignmentStatus.CONFIRMED);
      a.getFlight().setCrewScheduleSynced(false);               // now let the sync job announce it
      log.info("SAGA step 3: assignment {} CONFIRMED", a.getId());
    } else {
      a.setStatus(AssignmentStatus.REJECTED);
      a.setStatusReason(result.reason());
      log.info("SAGA step 3: assignment {} REJECTED: {}", a.getId(), result.reason());
    }
  }
}
