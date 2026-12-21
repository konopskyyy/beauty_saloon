package com.beautysaloon.app.health;

import com.fasterxml.jackson.annotation.JsonValue;

public enum HealthStatus {
  OK("ok"),
  DEGRADED("degraded");

  private final String value;

  HealthStatus(String value) {
    this.value = value;
  }

  @JsonValue
  public String value() {
    return value;
  }
}
