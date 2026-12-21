package com.beautysaloon.app.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

  private final DatabaseHealthQuery databaseHealthQuery;

  public HealthController(DatabaseHealthQuery databaseHealthQuery) {
    this.databaseHealthQuery = databaseHealthQuery;
  }

  @GetMapping("/health")
  public HealthResponse health() {
    boolean databaseUp = databaseHealthQuery.isDatabaseAvailable();
    return new HealthResponse(
        databaseUp ? HealthStatus.OK : HealthStatus.DEGRADED,
        databaseUp ? DatabaseStatus.UP : DatabaseStatus.DOWN);
  }
}
