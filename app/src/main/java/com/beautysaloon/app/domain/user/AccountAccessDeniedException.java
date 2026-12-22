package com.beautysaloon.app.domain.user;

public class AccountAccessDeniedException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public AccountAccessDeniedException() {
    super("You can only access your own account");
  }
}
