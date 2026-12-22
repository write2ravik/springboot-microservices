package com.learning.libraryservice.service;

import com.learning.libraryservice.entity.AuditLog;
import com.learning.libraryservice.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

  private final AuditLogRepository auditLogRepository;

  public AuditService(AuditLogRepository auditLogRepository) {
    this.auditLogRepository = auditLogRepository;
  }

  /**
   * REQUIRES_NEW: suspends the caller's transaction, runs in its OWN transaction (own DB connection)
   * and commits immediately - so the audit row survives a rollback of the caller.
   */
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void record(String action, String details) {
    auditLogRepository.save(new AuditLog(action, details));
  }

  /** MANDATORY: must be called inside an existing transaction, otherwise IllegalTransactionStateException. */
  @Transactional(propagation = Propagation.MANDATORY)
  public void recordInCurrentTx(String action, String details) {
    auditLogRepository.save(new AuditLog(action, details));
  }
}
