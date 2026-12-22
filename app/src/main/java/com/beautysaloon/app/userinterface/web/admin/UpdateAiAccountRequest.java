package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.application.ai.UpdateAiAccountCommand;
import com.beautysaloon.app.domain.ai.AiProvider;

public record UpdateAiAccountRequest(
    String name, AiProvider provider, String apiKey, Boolean active) {

  public UpdateAiAccountCommand toCommand() {
    return new UpdateAiAccountCommand(name, provider, apiKey, active);
  }
}
