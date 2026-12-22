package com.beautysaloon.app.application.ai;

/** Produces a short, non-reversible display hint for an API key. */
public final class ApiKeyMasker {

  private static final int PREFIX_LENGTH = 3;
  private static final int SUFFIX_LENGTH = 4;
  private static final int MIN_LENGTH = 12;
  private static final String HIDDEN = "••••••••";

  private ApiKeyMasker() {}

  public static String mask(String apiKey) {
    if (apiKey == null || apiKey.length() < MIN_LENGTH) {
      return HIDDEN;
    }
    String prefix = apiKey.substring(0, PREFIX_LENGTH);
    String suffix = apiKey.substring(apiKey.length() - SUFFIX_LENGTH);
    return prefix + HIDDEN + suffix;
  }
}
