package com.beautysaloon.app.application.ai;

/** Port for authenticated encryption of AI provider API keys, implemented in infrastructure. */
public interface ApiKeyCipher {

  String encrypt(String plainApiKey);

  String decrypt(String encryptedApiKey);
}
