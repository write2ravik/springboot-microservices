package com.learning.libraryservice.txdemo;

import com.learning.libraryservice.entity.Category;
import com.learning.libraryservice.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Phase 4 - LEARNING DEMO ONLY (not business code).
 * A SEPARATE bean, so that calls from TxDemoService go through the Spring proxy
 * and the propagation settings below are really applied.
 */
@Service
public class TxDemoHelper {

  private final CategoryRepository categoryRepository;

  public TxDemoHelper(CategoryRepository categoryRepository) {
    this.categoryRepository = categoryRepository;
  }

  /** REQUIRED (default): JOINS the caller's transaction. Its failure marks the WHOLE transaction rollback-only. */
  @Transactional
  public void saveThenFail(String name) {
    categoryRepository.save(category(name));
    throw new IllegalStateException("inner (REQUIRED) failed");
  }

  /** REQUIRES_NEW: its own transaction. Its failure rolls back only itself. */
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void saveThenFailInNewTx(String name) {
    categoryRepository.save(category(name));
    throw new IllegalStateException("inner (REQUIRES_NEW) failed");
  }

  static Category category(String name) {
    Category category = new Category();
    category.setCategoryName(name);
    return category;
  }
}
