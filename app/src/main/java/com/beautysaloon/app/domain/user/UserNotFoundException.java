package com.beautysaloon.app.domain.user;

public class UserNotFoundException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public UserNotFoundException(Long id) {
    super("User not found: " + id);
  }

  public UserNotFoundException(String email) {
    super("User not found: " + email);
  }
}
