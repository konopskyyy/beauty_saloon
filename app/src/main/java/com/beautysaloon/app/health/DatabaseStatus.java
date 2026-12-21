package com.beautysaloon.app.health;

import com.fasterxml.jackson.annotation.JsonValue;

public enum DatabaseStatus {
  UP("up"),
  DOWN("down");

  private final String value;

  DatabaseStatus(String value) {
    this.value = value;
  }

  @JsonValue
  public String value() {
    return value;
  }
}
