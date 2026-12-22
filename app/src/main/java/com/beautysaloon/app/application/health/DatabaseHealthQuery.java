package com.beautysaloon.app.application.health;

import com.beautysaloon.app.domain.health.DatabaseHealthRepository;
import com.beautysaloon.app.domain.health.DatabaseStatus;
import com.beautysaloon.app.domain.health.HealthStatus;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

/**
 * Query side (CQS): read-only check of the database connection. Reports unavailability as a result
 * instead of throwing.
 */
@Service
public class DatabaseHealthQuery {

  private static final int EXPECTED_PING_RESULT = 1;

  private final DatabaseHealthRepository repository;

  public DatabaseHealthQuery(DatabaseHealthRepository repository) {
    this.repository = repository;
  }

  public HealthReport check() {
    boolean databaseUp;
    try {
      databaseUp = repository.ping() == EXPECTED_PING_RESULT;
    } catch (DataAccessException exception) {
      databaseUp = false;
    }
    return new HealthReport(
        databaseUp ? HealthStatus.OK : HealthStatus.DEGRADED,
        databaseUp ? DatabaseStatus.UP : DatabaseStatus.DOWN);
  }
}
