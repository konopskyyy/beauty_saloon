package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.application.ai.CreateAiAccountCommand;
import com.beautysaloon.app.domain.ai.AiProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateAiAccountRequest(
    @NotBlank String name,
    @NotNull AiProvider provider,
    @NotBlank String apiKey,
    @NotNull Boolean active) {

  public CreateAiAccountCommand toCommand() {
    return new CreateAiAccountCommand(name, provider, apiKey, Boolean.TRUE.equals(active));
  }
}
