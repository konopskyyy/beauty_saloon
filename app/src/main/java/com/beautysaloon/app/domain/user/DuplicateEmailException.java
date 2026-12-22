package com.beautysaloon.app.domain.user;

public class DuplicateEmailException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public DuplicateEmailException(String email) {
    super("Email already in use: " + email);
  }
}
