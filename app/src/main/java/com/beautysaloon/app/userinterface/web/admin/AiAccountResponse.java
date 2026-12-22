package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.domain.ai.AiAccount;
import com.beautysaloon.app.domain.ai.AiProvider;
import java.time.Instant;

/** API view of an AI account; exposes only a masked key, never the encrypted or plaintext key. */
public record AiAccountResponse(
    Long id,
    String name,
    AiProvider provider,
    String apiKeyMask,
    boolean active,
    Instant createdAt) {

  public static AiAccountResponse from(AiAccount account) {
    return new AiAccountResponse(
        account.getId(),
        account.getName(),
        account.getProvider(),
        account.getApiKeyMask(),
        account.isActive(),
        account.getCreatedAt());
  }
}
