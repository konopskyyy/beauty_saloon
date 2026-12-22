package com.beautysaloon.app.infrastructure.persistence.jpa;

import com.beautysaloon.app.domain.ai.AiAccount;
import com.beautysaloon.app.domain.ai.AiAccountQuery;
import com.beautysaloon.app.domain.ai.AiAccountRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
public class JpaAiAccountRepositoryAdapter implements AiAccountRepository {

  private static final Set<String> SORT_FIELDS =
      Set.of("id", "name", "provider", "active", "createdAt");
  private static final int MAX_LIMIT = 100;

  private final SpringDataAiAccountRepository springDataRepository;

  public JpaAiAccountRepositoryAdapter(SpringDataAiAccountRepository springDataRepository) {
    this.springDataRepository = springDataRepository;
  }

  @Override
  public Optional<AiAccount> findById(Long id) {
    return springDataRepository.findById(id).map(JpaAiAccountEntity::toDomain);
  }

  @Override
  public Optional<AiAccount> findByNameIgnoreCase(String name) {
    return springDataRepository.findByNameIgnoreCase(name).map(JpaAiAccountEntity::toDomain);
  }

  @Override
  public boolean existsByNameIgnoreCase(String name) {
    return springDataRepository.existsByNameIgnoreCase(name);
  }

  @Override
  public AiAccountQuery.Page findAll(
      AiAccountQuery.Filter filter, AiAccountQuery.Sort sort, AiAccountQuery.Range range) {
    int limit = Math.max(1, Math.min(range.limit(), MAX_LIMIT));
    int offset = Math.max(0, range.offset());
    Page<JpaAiAccountEntity> page =
        springDataRepository.findAll(
            toSpecification(filter), PageRequest.of(offset / limit, limit, toSort(sort)));
    List<AiAccount> content = page.getContent().stream().map(JpaAiAccountEntity::toDomain).toList();
    return new AiAccountQuery.Page(content, page.getTotalElements(), offset);
  }

  @Override
  public AiAccount save(AiAccount account) {
    JpaAiAccountEntity saved = springDataRepository.save(JpaAiAccountEntity.fromDomain(account));
    account.assignId(saved.getId());
    return account;
  }

  @Override
  public void delete(AiAccount account) {
    springDataRepository.delete(JpaAiAccountEntity.fromDomain(account));
  }

  private static Specification<JpaAiAccountEntity> toSpecification(AiAccountQuery.Filter filter) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (filter != null) {
        if (filter.search() != null && !filter.search().isBlank()) {
          String pattern = "%" + filter.search().trim().toLowerCase() + "%";
          predicates.add(
              cb.or(
                  cb.like(cb.lower(root.get("name")), pattern),
                  cb.like(cb.lower(root.get("provider").as(String.class)), pattern)));
        }
        if (filter.provider() != null) {
          predicates.add(cb.equal(root.get("provider"), filter.provider()));
        }
        if (filter.active() != null) {
          predicates.add(cb.equal(root.get("active"), filter.active()));
        }
      }
      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }

  private static Sort toSort(AiAccountQuery.Sort sort) {
    if (sort == null || sort.field() == null || !SORT_FIELDS.contains(sort.field())) {
      return Sort.by(Sort.Direction.ASC, "id");
    }
    Sort.Direction direction =
        sort.direction() == AiAccountQuery.Sort.Direction.DESC
            ? Sort.Direction.DESC
            : Sort.Direction.ASC;
    return Sort.by(direction, sort.field());
  }
}
