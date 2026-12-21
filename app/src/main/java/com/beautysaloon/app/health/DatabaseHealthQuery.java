package com.beautysaloon.app.health;

/**
 * Query side (CQS): read-only check of the database connection.
 * Never mutates state and reports unavailability as a result instead of throwing.
 */
public interface DatabaseHealthQuery {

    boolean isDatabaseAvailable();
}
