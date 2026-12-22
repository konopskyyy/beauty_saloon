package com.beautysaloon.app.application.ai;

import com.beautysaloon.app.domain.ai.AiProvider;

public record UpdateAiAccountCommand(
    String name, AiProvider provider, String apiKey, Boolean active) {}
