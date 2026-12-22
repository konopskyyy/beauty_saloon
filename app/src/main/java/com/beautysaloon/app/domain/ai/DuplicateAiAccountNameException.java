package com.beautysaloon.app.domain.ai;

public class DuplicateAiAccountNameException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public DuplicateAiAccountNameException(String name) {
    super("AI account name already in use: " + name);
  }
}
