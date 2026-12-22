package com.beautysaloon.app.domain.user;

public class AdminSelfModificationException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public AdminSelfModificationException(String message) {
    super(message);
  }
}
