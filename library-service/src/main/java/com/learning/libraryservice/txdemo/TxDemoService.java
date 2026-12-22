package com.learning.libraryservice.txdemo;

import com.learning.libraryservice.repository.CategoryRepository;
import com.learning.libraryservice.service.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

/**
 * Phase 4 - LEARNING DEMO ONLY (not business code).
 * Every method saves a Category with the given name, then does something.
 * The tests check afterwards: was the category committed or rolled back?
 */
@Service
public class TxDemoService {

  private final CategoryRepository categoryRepository;
  private final TxDemoHelper helper;
  private final AuditService auditService;

  public TxDemoService(CategoryRepository categoryRepository, TxDemoHelper helper, AuditService auditService) {
    this.categoryRepository = categoryRepository;
    this.helper = helper;
    this.auditService = auditService;
  }

  private void save(String name) {
    categoryRepository.save(TxDemoHelper.category(name));
  }

  // ============ T1. Rollback rules ============

  @Transactional
  public void saveThenThrowRuntime(String name) {
    save(name);
    throw new IllegalStateException("runtime failure");          // unchecked -> ROLLBACK
  }

  @Transactional
  public void saveThenThrowChecked(String name) throws IOException {
    save(name);
    throw new IOException("checked failure");                    // checked -> COMMIT (default rule!)
  }

  @Transactional(rollbackFor = Exception.class)
  public void saveThenThrowCheckedWithRollbackFor(String name) throws IOException {
    save(name);
    throw new IOException("checked failure");                    // rollbackFor -> ROLLBACK
  }

  @Transactional
  public void saveThenSwallow(String name) {
    save(name);
    try {
      throw new IllegalStateException("swallowed");
    } catch (IllegalStateException e) {
      // the proxy never sees the exception -> COMMIT
    }
  }

  // ============ T1. Self-invocation ============

  /** NOT annotated. Calls a @Transactional method of the SAME class via 'this' -> the proxy is bypassed. */
  public void callInnerViaThis(String name) {
    this.saveThenThrowRuntime(name);   // no transaction around it: repository.save() commits on its own
  }

  // ============ T1. readOnly ============

  @Transactional(readOnly = true)
  public void renameInReadOnly(Long categoryId, String newName) {
    categoryRepository.findById(categoryId).orElseThrow().setCategoryName(newName);   // not flushed
  }

  @Transactional(readOnly = true)
  public void insertInReadOnly(String name) {
    save(name);                         // Postgres: cannot execute INSERT in a read-only transaction
  }

  // ============ T2. Propagation ============

  @Transactional
  public void outerCatchesInnerRequiredFailure(String outerName, String innerName) {
    save(outerName);
    try {
      helper.saveThenFail(innerName);   // REQUIRED: same transaction, now marked rollback-only
    } catch (IllegalStateException e) {
      // "handled"... but the shared transaction can no longer commit -> UnexpectedRollbackException
    }
  }

  @Transactional
  public void outerCatchesInnerRequiresNewFailure(String outerName, String innerName) {
    save(outerName);
    try {
      helper.saveThenFailInNewTx(innerName);   // REQUIRES_NEW: only the inner transaction rolls back
    } catch (IllegalStateException e) {
      // outer transaction is untouched -> commits
    }
  }

  @Transactional
  public void auditSurvivesOuterRollback(String name) {
    save(name);
    auditService.record("CATEGORY_CREATE_ATTEMPT", name);   // REQUIRES_NEW: committed right now
    throw new IllegalStateException("outer failed after audit");
  }
}
