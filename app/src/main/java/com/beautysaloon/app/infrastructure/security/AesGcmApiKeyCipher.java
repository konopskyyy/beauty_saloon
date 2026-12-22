package com.beautysaloon.app.infrastructure.security;

import com.beautysaloon.app.application.ai.ApiKeyCipher;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** AES-256-GCM cipher for AI API keys stored at rest. Plaintext keys are never persisted. */
@Component
public class AesGcmApiKeyCipher implements ApiKeyCipher {

  private static final String CIPHER_PREFIX = "enc:v1:";
  private static final String ALGORITHM = "AES/GCM/NoPadding";
  private static final int KEY_BYTES = 32;
  private static final int IV_BYTES = 12;
  private static final int TAG_BITS = 128;
  private static final String DEV_DEFAULT_KEY_BASE64 =
      "YmVhdXR5LXNhbG9vbi1kZXYtYWkta2V5LTMyYnl0ZSE=";
  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  private final SecretKeySpec secretKey;

  public AesGcmApiKeyCipher(
      @Value("${app.security.ai-key-secret}") String base64Secret,
      @Value("${spring.profiles.active:}") String activeProfiles) {
    if (base64Secret.equals(DEV_DEFAULT_KEY_BASE64) && activeProfiles.contains("prod")) {
      throw new IllegalStateException("AI_KEY_SECRET must be set to a unique key in production");
    }
    byte[] keyBytes;
    try {
      keyBytes = Base64.getDecoder().decode(base64Secret);
    } catch (IllegalArgumentException exception) {
      throw new IllegalStateException("AI_KEY_SECRET must be valid Base64", exception);
    }
    if (keyBytes.length != KEY_BYTES) {
      throw new IllegalStateException("AI_KEY_SECRET must decode to 32 bytes for AES-256");
    }
    this.secretKey = new SecretKeySpec(keyBytes, "AES");
    Arrays.fill(keyBytes, (byte) 0);
  }

  @Override
  public String encrypt(String plainApiKey) {
    if (plainApiKey == null || plainApiKey.isBlank()) {
      throw new IllegalArgumentException("API key must not be blank");
    }
    byte[] iv = new byte[IV_BYTES];
    SECURE_RANDOM.nextBytes(iv);
    try {
      Cipher cipher = Cipher.getInstance(ALGORITHM);
      cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_BITS, iv));
      byte[] ciphertext = cipher.doFinal(plainApiKey.getBytes(StandardCharsets.UTF_8));
      ByteBuffer buffer = ByteBuffer.allocate(iv.length + ciphertext.length);
      buffer.put(iv);
      buffer.put(ciphertext);
      return CIPHER_PREFIX + Base64.getEncoder().encodeToString(buffer.array());
    } catch (GeneralSecurityException exception) {
      throw new IllegalStateException("Unable to encrypt AI API key", exception);
    }
  }

  @Override
  public String decrypt(String encryptedApiKey) {
    if (encryptedApiKey == null || !encryptedApiKey.startsWith(CIPHER_PREFIX)) {
      throw new IllegalArgumentException("Unsupported encrypted API key format");
    }
    byte[] decoded;
    try {
      decoded = Base64.getDecoder().decode(encryptedApiKey.substring(CIPHER_PREFIX.length()));
    } catch (IllegalArgumentException exception) {
      throw new IllegalArgumentException("Invalid encrypted API key encoding", exception);
    }
    if (decoded.length <= IV_BYTES + TAG_BITS / 8) {
      throw new IllegalArgumentException("Invalid encrypted API key length");
    }
    try {
      Cipher cipher = Cipher.getInstance(ALGORITHM);
      cipher.init(
          Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_BITS, decoded, 0, IV_BYTES));
      byte[] plaintext = cipher.doFinal(decoded, IV_BYTES, decoded.length - IV_BYTES);
      return new String(plaintext, StandardCharsets.UTF_8);
    } catch (GeneralSecurityException exception) {
      throw new IllegalStateException("Unable to decrypt AI API key", exception);
    }
  }
}
