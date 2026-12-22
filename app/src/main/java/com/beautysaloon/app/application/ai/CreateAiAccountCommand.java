package com.beautysaloon.app.application.ai;

import com.beautysaloon.app.domain.ai.AiProvider;

public record CreateAiAccountCommand(
    String name, AiProvider provider, String apiKey, boolean active) {}
