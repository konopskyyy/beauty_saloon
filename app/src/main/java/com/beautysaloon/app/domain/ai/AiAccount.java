package com.beautysaloon.app.domain.ai;

import java.time.Instant;
import java.util.Objects;

/**
 * AI provider account aggregate. Stores only the encrypted API key and a non-reversible mask; the
 * plaintext key is never persisted or returned by the application.
 */
public class AiAccount {

  private Long id;
  private String name;
  private AiProvider provider;
  private String encryptedApiKey;
  private String apiKeyMask;
  private boolean active;
  private Instant createdAt;

  public AiAccount(
      Long id,
      String name,
      AiProvider provider,
      String encryptedApiKey,
      String apiKeyMask,
      boolean active,
      Instant createdAt) {
    this.id = id;
    this.name = Objects.requireNonNull(name);
    this.provider = Objects.requireNonNull(provider);
    this.encryptedApiKey = Objects.requireNonNull(encryptedApiKey);
    this.apiKeyMask = Objects.requireNonNull(apiKeyMask);
    this.active = active;
    this.createdAt = Objects.requireNonNull(createdAt);
  }

  public static AiAccount newAccount(
      String name,
      AiProvider provider,
      String encryptedApiKey,
      String apiKeyMask,
      boolean active,
      Instant createdAt) {
    return new AiAccount(null, name, provider, encryptedApiKey, apiKeyMask, active, createdAt);
  }

  public Long getId() {
    return id;
  }

  public void assignId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void changeName(String name) {
    this.name = Objects.requireNonNull(name);
  }

  public AiProvider getProvider() {
    return provider;
  }

  public void changeProvider(AiProvider provider) {
    this.provider = Objects.requireNonNull(provider);
  }

  public String getEncryptedApiKey() {
    return encryptedApiKey;
  }

  public void changeEncryptedApiKey(String encryptedApiKey, String apiKeyMask) {
    this.encryptedApiKey = Objects.requireNonNull(encryptedApiKey);
    this.apiKeyMask = Objects.requireNonNull(apiKeyMask);
  }

  public String getApiKeyMask() {
    return apiKeyMask;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
