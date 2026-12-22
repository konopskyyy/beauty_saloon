package com.beautysaloon.app.application.ai;

import com.beautysaloon.app.domain.ai.AiAccountQuery;
import com.beautysaloon.app.domain.ai.AiAccountRepository;
import org.springframework.stereotype.Service;

/** Read-side use case for the admin AI accounts listing. */
@Service
public class AdminAiAccountQuery {

  private final AiAccountRepository repository;

  public AdminAiAccountQuery(AiAccountRepository repository) {
    this.repository = repository;
  }

  public AiAccountQuery.Page list(
      AiAccountQuery.Filter filter, AiAccountQuery.Sort sort, AiAccountQuery.Range range) {
    return repository.findAll(filter, sort, range);
  }
}
