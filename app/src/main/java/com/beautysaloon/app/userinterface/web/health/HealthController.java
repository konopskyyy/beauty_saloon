package com.beautysaloon.app.userinterface.web.health;

import com.beautysaloon.app.application.health.DatabaseHealthQuery;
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
    return HealthResponse.from(databaseHealthQuery.check());
  }
}
