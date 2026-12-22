package com.beautysaloon.app.userinterface.web.health;

import com.beautysaloon.app.application.health.HealthReport;

public record HealthResponse(String status, String database) {

  public static HealthResponse from(HealthReport report) {
    return new HealthResponse(
        report.status().name().toLowerCase(), report.database().name().toLowerCase());
  }
}
