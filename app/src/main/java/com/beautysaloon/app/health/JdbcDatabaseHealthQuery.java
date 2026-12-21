package com.beautysaloon.app.health;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Component
public class JdbcDatabaseHealthQuery implements DatabaseHealthQuery {

  private static final int EXPECTED_PING_RESULT = 1;

  private final DatabaseHealthRepository repository;

  public JdbcDatabaseHealthQuery(DatabaseHealthRepository repository) {
    this.repository = repository;
  }

  @Override
  public boolean isDatabaseAvailable() {
    try {
      return repository.ping() == EXPECTED_PING_RESULT;
    } catch (DataAccessException exception) {
      return false;
    }
  }
}
