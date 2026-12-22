package com.learning.libraryservice.tx;

import com.learning.libraryservice.entity.Category;
import com.learning.libraryservice.repository.AuditLogRepository;
import com.learning.libraryservice.repository.CategoryRepository;
import com.learning.libraryservice.service.AuditService;
import com.learning.libraryservice.txdemo.TxDemoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.UnexpectedRollbackException;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Phase 4 - T1 + T2. A FULL Spring context and NO test transaction:
 * every service call really commits or rolls back, exactly as in production.
 * (@DataJpaTest would wrap each test in one transaction and hide all of this.)
 * Data created here is deleted in @AfterEach.
 */
@SpringBootTest
@ActiveProfiles("test")
class TransactionBehaviourTest {

  @Autowired TxDemoService demo;
  @Autowired AuditService auditService;
  @Autowired CategoryRepository categoryRepository;
  @Autowired AuditLogRepository auditLogRepository;
  @Autowired TransactionTemplate tx;

  @AfterEach
  void cleanUp() {
    tx.executeWithoutResult(s -> {
      categoryRepository.deleteByCategoryNameStartingWith("tx-");
      auditLogRepository.deleteAll();
    });
  }

  private boolean committed(String name) {
    return categoryRepository.existsByCategoryName(name);   // runs in its own, new transaction
  }

  // ---------------- T1. Rollback rules ----------------

  @Test
  void runtimeException_rollsBack() {
    assertThatThrownBy(() -> demo.saveThenThrowRuntime("tx-runtime")).isInstanceOf(IllegalStateException.class);
    assertThat(committed("tx-runtime")).isFalse();
  }

  @Test
  void checkedException_commits() {
    assertThatThrownBy(() -> demo.saveThenThrowChecked("tx-checked")).isInstanceOf(IOException.class);
    assertThat(committed("tx-checked")).isTrue();            // surprise: committed despite the exception
  }

  @Test
  void checkedException_withRollbackFor_rollsBack() {
    assertThatThrownBy(() -> demo.saveThenThrowCheckedWithRollbackFor("tx-rollbackfor")).isInstanceOf(IOException.class);
    assertThat(committed("tx-rollbackfor")).isFalse();
  }

  @Test
  void swallowedException_commits() {
    demo.saveThenSwallow("tx-swallowed");
    assertThat(committed("tx-swallowed")).isTrue();
  }

  @Test
  void selfInvocation_bypassesTheProxy_noRollback() {
    assertThatThrownBy(() -> demo.callInnerViaThis("tx-self")).isInstanceOf(IllegalStateException.class);
    assertThat(committed("tx-self")).isTrue();               // compare with runtimeException_rollsBack
  }

  @Test
  void readOnly_changesAreNotFlushed() {
    Long id = tx.execute(s -> {
      Category c = new Category();
      c.setCategoryName("tx-readonly");
      return categoryRepository.save(c).getId();
    });

    demo.renameInReadOnly(id, "tx-readonly-renamed");

    assertThat(committed("tx-readonly")).isTrue();
    assertThat(committed("tx-readonly-renamed")).isFalse();
  }

  @Test
  void readOnly_insertIsRejectedByPostgres() {
    assertThatThrownBy(() -> demo.insertInReadOnly("tx-readonly-insert"))
        .hasStackTraceContaining("read-only transaction");
  }

  // ---------------- T2. Propagation ----------------

  @Test
  void required_innerFailureCaught_outerGetsUnexpectedRollback() {
    assertThatThrownBy(() -> demo.outerCatchesInnerRequiredFailure("tx-outer1", "tx-inner1"))
        .isInstanceOf(UnexpectedRollbackException.class);
    assertThat(committed("tx-outer1")).isFalse();            // ONE shared transaction: everything rolled back
    assertThat(committed("tx-inner1")).isFalse();
  }

  @Test
  void requiresNew_innerFailureCaught_outerCommits() {
    demo.outerCatchesInnerRequiresNewFailure("tx-outer2", "tx-inner2");
    assertThat(committed("tx-outer2")).isTrue();
    assertThat(committed("tx-inner2")).isFalse();
  }

  @Test
  void requiresNew_auditSurvivesOuterRollback() {
    assertThatThrownBy(() -> demo.auditSurvivesOuterRollback("tx-audit")).isInstanceOf(IllegalStateException.class);
    assertThat(committed("tx-audit")).isFalse();                         // business data rolled back
    assertThat(auditLogRepository.existsByDetails("tx-audit")).isTrue(); // audit row committed
  }

  @Test
  void mandatory_withoutTransaction_fails() {
    assertThatThrownBy(() -> auditService.recordInCurrentTx("X", "tx-mandatory"))
        .isInstanceOf(IllegalTransactionStateException.class);
  }
}
