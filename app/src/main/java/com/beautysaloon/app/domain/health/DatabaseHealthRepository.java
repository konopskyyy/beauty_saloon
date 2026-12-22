package com.beautysaloon.app.domain.health;

/** Domain port for database availability checks. */
public interface DatabaseHealthRepository {

  int ping();
}
