package com.beautysaloon.app.health;

/**
 * Repository port used by the database health query.
 */
public interface DatabaseHealthRepository {

    /**
     * Executes a trivial query against the database.
     *
     * @return the value returned by the database, expected to be {@code 1}
     */
    int ping();
}
