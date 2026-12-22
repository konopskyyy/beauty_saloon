package com.beautysaloon.app.infrastructure.persistence.jpa;

import com.beautysaloon.app.domain.ai.AiAccount;
import com.beautysaloon.app.domain.ai.AiProvider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ai_accounts")
public class JpaAiAccountEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 100)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private AiProvider provider;

  @Column(name = "encrypted_api_key", nullable = false, length = 1024)
  private String encryptedApiKey;

  @Column(name = "api_key_mask", nullable = false, length = 100)
  private String apiKeyMask;

  @Column(nullable = false)
  private boolean active = true;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  protected JpaAiAccountEntity() {}

  public Long getId() {
    return id;
  }

  public static JpaAiAccountEntity fromDomain(AiAccount account) {
    JpaAiAccountEntity entity = new JpaAiAccountEntity();
    entity.id = account.getId();
    entity.name = account.getName();
    entity.provider = account.getProvider();
    entity.encryptedApiKey = account.getEncryptedApiKey();
    entity.apiKeyMask = account.getApiKeyMask();
    entity.active = account.isActive();
    entity.createdAt = account.getCreatedAt();
    return entity;
  }

  public AiAccount toDomain() {
    return new AiAccount(id, name, provider, encryptedApiKey, apiKeyMask, active, createdAt);
  }
}
