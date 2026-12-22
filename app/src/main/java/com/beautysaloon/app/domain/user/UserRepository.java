package com.beautysaloon.app.domain.user;

import java.util.Optional;

/** Domain port for user persistence, implemented in the infrastructure layer. */
public interface UserRepository {

  Optional<User> findById(Long id);

  Optional<User> findByEmailIgnoreCase(String email);

  boolean existsByEmailIgnoreCase(String email);

  UserQuery.Page findAll(UserQuery.Filter filter, UserQuery.Sort sort, UserQuery.Range range);

  User save(User user);

  void delete(User user);
}
