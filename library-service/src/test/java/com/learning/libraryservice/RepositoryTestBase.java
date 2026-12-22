package com.learning.libraryservice;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
public abstract class RepositoryTestBase {

  @Autowired
  protected TestEntityManager entityManager;
  @Autowired
  private EntityManagerFactory entityManagerFactory;

  private Statistics stats() {
    return entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
  }

  /**
   * Empty the persistence context and reset the counter, so only what follows is measured.
   */
  protected void startCounting() {
    entityManager.clear();          // otherwise entities already loaded come from the 1st-level cache, with no SELECT
    stats().clear();
  }

  protected long queryCount() {
    return stats().getPrepareStatementCount();
  }
}
