package com.beautysaloon.app.infrastructure.persistence.jdbc;

import com.beautysaloon.app.domain.health.DatabaseHealthRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcDatabaseHealthRepository implements DatabaseHealthRepository {

  private static final String PING_QUERY = "SELECT 1";
  private static final int UNAVAILABLE_RESULT = 0;

  private final JdbcTemplate jdbcTemplate;

  public JdbcDatabaseHealthRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  public int ping() {
    Integer result = jdbcTemplate.queryForObject(PING_QUERY, Integer.class);
    return result != null ? result : UNAVAILABLE_RESULT;
  }
}
