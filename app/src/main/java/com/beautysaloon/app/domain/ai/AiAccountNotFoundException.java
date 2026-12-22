package com.beautysaloon.app.domain.ai;

public class AiAccountNotFoundException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public AiAccountNotFoundException(Long id) {
    super("AI account not found: " + id);
  }
}
