package com.beautysaloon.app.application.ai;

import com.beautysaloon.app.domain.ai.AiAccount;
import com.beautysaloon.app.domain.ai.AiAccountNotFoundException;
import com.beautysaloon.app.domain.ai.AiAccountRepository;
import com.beautysaloon.app.domain.ai.DuplicateAiAccountNameException;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class AiAccountService {

  private final AiAccountRepository repository;
  private final ApiKeyCipher cipher;
  private final Clock clock;

  public AiAccountService(AiAccountRepository repository, ApiKeyCipher cipher, Clock clock) {
    this.repository = repository;
    this.cipher = cipher;
    this.clock = clock;
  }

  public AiAccount create(CreateAiAccountCommand command) {
    String name = normalizeName(command.name());
    if (repository.existsByNameIgnoreCase(name)) {
      throw new DuplicateAiAccountNameException(name);
    }
    String encryptedKey = cipher.encrypt(command.apiKey());
    AiAccount account =
        AiAccount.newAccount(
            name,
            command.provider(),
            encryptedKey,
            ApiKeyMasker.mask(command.apiKey()),
            command.active(),
            Instant.now(clock));
    return repository.save(account);
  }

  public AiAccount update(Long id, UpdateAiAccountCommand command) {
    AiAccount account = requireAccount(id);
    if (command.name() != null && !command.name().isBlank()) {
      String name = normalizeName(command.name());
      if (!name.equalsIgnoreCase(account.getName()) && repository.existsByNameIgnoreCase(name)) {
        throw new DuplicateAiAccountNameException(name);
      }
      account.changeName(name);
    }
    if (command.provider() != null) {
      account.changeProvider(command.provider());
    }
    if (command.apiKey() != null && !command.apiKey().isBlank()) {
      account.changeEncryptedApiKey(
          cipher.encrypt(command.apiKey()), ApiKeyMasker.mask(command.apiKey()));
    }
    if (command.active() != null) {
      account.setActive(command.active());
    }
    return repository.save(account);
  }

  public AiAccount delete(Long id) {
    AiAccount account = requireAccount(id);
    repository.delete(account);
    return account;
  }

  public AiAccount getById(Long id) {
    return requireAccount(id);
  }

  private AiAccount requireAccount(Long id) {
    return repository.findById(id).orElseThrow(() -> new AiAccountNotFoundException(id));
  }

  private static String normalizeName(String name) {
    return name.trim();
  }
}
