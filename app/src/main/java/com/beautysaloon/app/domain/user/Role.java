package com.beautysaloon.app.domain.user;

public enum Role {
  USER,
  ADMIN;

  public String authority() {
    return "ROLE_" + name();
  }
}
