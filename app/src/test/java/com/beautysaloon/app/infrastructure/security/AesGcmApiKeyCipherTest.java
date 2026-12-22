package com.beautysaloon.app.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;
import org.junit.jupiter.api.Test;

class AesGcmApiKeyCipherTest {

  private static final String VALID_KEY =
      Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());
  private static final String PLAIN_KEY = "sk-live-secret-api-key-9876543210";

  @Test
  void encryptsAndDecryptsWithRandomIv() {
    AesGcmApiKeyCipher cipher = new AesGcmApiKeyCipher(VALID_KEY, "test");

    String first = cipher.encrypt(PLAIN_KEY);
    String second = cipher.encrypt(PLAIN_KEY);

    assertThat(first).startsWith("enc:v1:").doesNotContain(PLAIN_KEY);
    assertThat(second).isNotEqualTo(first);
    assertThat(cipher.decrypt(first)).isEqualTo(PLAIN_KEY);
    assertThat(cipher.decrypt(second)).isEqualTo(PLAIN_KEY);
  }

  @Test
  void rejectsTamperedCiphertextAndBlankInput() {
    AesGcmApiKeyCipher cipher = new AesGcmApiKeyCipher(VALID_KEY, "test");
    String encrypted = cipher.encrypt(PLAIN_KEY);

    String tampered =
        encrypted.substring(0, encrypted.length() - 2) + (encrypted.endsWith("AA") ? "BB" : "AA");
    assertThatThrownBy(() -> cipher.decrypt(tampered))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("decrypt");
    assertThatThrownBy(() -> cipher.decrypt("plain-text"))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> cipher.encrypt("  ")).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejectsInvalidOrDefaultProductionKey() {
    String devDefault = "YmVhdXR5LXNhbG9vbi1kZXYtYWkta2V5LTMyYnl0ZSE=";
    assertThatThrownBy(() -> new AesGcmApiKeyCipher(devDefault, "prod"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("AI_KEY_SECRET");
    assertThatThrownBy(() -> new AesGcmApiKeyCipher("not-base64!!!", "test"))
        .isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(
            () ->
                new AesGcmApiKeyCipher(
                    Base64.getEncoder().encodeToString("too-short".getBytes()), "test"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("32 bytes");
  }
}
