package com.beautysaloon.app.domain.ai;

import java.util.Optional;

/** Domain port for AI account persistence, implemented in the infrastructure layer. */
public interface AiAccountRepository {

  Optional<AiAccount> findById(Long id);

  Optional<AiAccount> findByNameIgnoreCase(String name);

  boolean existsByNameIgnoreCase(String name);

  AiAccountQuery.Page findAll(
      AiAccountQuery.Filter filter, AiAccountQuery.Sort sort, AiAccountQuery.Range range);

  AiAccount save(AiAccount account);

  void delete(AiAccount account);
}
