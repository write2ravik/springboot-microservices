package com.learning.libraryservice.repository;

import com.learning.libraryservice.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

  boolean existsByDetails(String details);
}
