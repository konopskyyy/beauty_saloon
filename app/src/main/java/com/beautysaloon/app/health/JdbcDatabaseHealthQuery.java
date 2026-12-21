package com.beautysaloon.app.health;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Component
public class JdbcDatabaseHealthQuery implements DatabaseHealthQuery {

    private final DatabaseHealthRepository repository;

    public JdbcDatabaseHealthQuery(DatabaseHealthRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean isDatabaseAvailable() {
        try {
            return repository.ping() == 1;
        } catch (DataAccessException exception) {
            return false;
        }
    }
}
