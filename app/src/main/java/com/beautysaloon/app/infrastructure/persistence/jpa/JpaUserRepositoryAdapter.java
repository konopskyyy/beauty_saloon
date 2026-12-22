package com.beautysaloon.app.infrastructure.persistence.jpa;

import com.beautysaloon.app.domain.user.User;
import com.beautysaloon.app.domain.user.UserQuery;
import com.beautysaloon.app.domain.user.UserRepository;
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
public class JpaUserRepositoryAdapter implements UserRepository {

  private static final Set<String> SORT_FIELDS =
      Set.of("id", "email", "firstName", "lastName", "role", "active", "createdAt");
  private static final int MAX_LIMIT = 100;

  private final SpringDataUserRepository springDataRepository;

  public JpaUserRepositoryAdapter(SpringDataUserRepository springDataRepository) {
    this.springDataRepository = springDataRepository;
  }

  @Override
  public Optional<User> findById(Long id) {
    return springDataRepository.findById(id).map(JpaUserEntity::toDomain);
  }

  @Override
  public Optional<User> findByEmailIgnoreCase(String email) {
    return springDataRepository.findByEmailIgnoreCase(email).map(JpaUserEntity::toDomain);
  }

  @Override
  public boolean existsByEmailIgnoreCase(String email) {
    return springDataRepository.existsByEmailIgnoreCase(email);
  }

  @Override
  public UserQuery.Page findAll(
      UserQuery.Filter filter, UserQuery.Sort sort, UserQuery.Range range) {
    int limit = Math.max(1, Math.min(range.limit(), MAX_LIMIT));
    int offset = Math.max(0, range.offset());
    Page<JpaUserEntity> page =
        springDataRepository.findAll(
            toSpecification(filter), PageRequest.of(offset / limit, limit, toSort(sort)));
    List<User> content = page.getContent().stream().map(JpaUserEntity::toDomain).toList();
    return new UserQuery.Page(content, page.getTotalElements(), offset);
  }

  @Override
  public User save(User user) {
    JpaUserEntity saved = springDataRepository.save(JpaUserEntity.fromDomain(user));
    user.assignId(saved.getId());
    return user;
  }

  @Override
  public void delete(User user) {
    springDataRepository.delete(JpaUserEntity.fromDomain(user));
  }

  private static Specification<JpaUserEntity> toSpecification(UserQuery.Filter filter) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (filter != null) {
        if (filter.search() != null && !filter.search().isBlank()) {
          String pattern = "%" + filter.search().trim().toLowerCase() + "%";
          predicates.add(
              cb.or(
                  cb.like(cb.lower(root.get("email")), pattern),
                  cb.like(cb.lower(root.get("firstName")), pattern),
                  cb.like(cb.lower(root.get("lastName")), pattern)));
        }
        if (filter.role() != null) {
          predicates.add(cb.equal(root.get("role"), filter.role()));
        }
        if (filter.active() != null) {
          predicates.add(cb.equal(root.get("active"), filter.active()));
        }
        if (filter.ids() != null && !filter.ids().isEmpty()) {
          predicates.add(root.get("id").in(filter.ids()));
        }
      }
      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }

  private static Sort toSort(UserQuery.Sort sort) {
    if (sort == null || sort.field() == null || !SORT_FIELDS.contains(sort.field())) {
      return Sort.by(Sort.Direction.ASC, "id");
    }
    Sort.Direction direction =
        sort.direction() == UserQuery.Sort.Direction.DESC
            ? Sort.Direction.DESC
            : Sort.Direction.ASC;
    return Sort.by(direction, sort.field());
  }
}
