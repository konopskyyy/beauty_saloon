package com.beautysaloon.app.application.user;

import com.beautysaloon.app.domain.user.UserQuery;
import com.beautysaloon.app.domain.user.UserRepository;
import org.springframework.stereotype.Service;

/** Read-side use case for the admin user listing. */
@Service
public class AdminUserQuery {

  private final UserRepository userRepository;

  public AdminUserQuery(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public UserQuery.Page list(UserQuery.Filter filter, UserQuery.Sort sort, UserQuery.Range range) {
    return userRepository.findAll(filter, sort, range);
  }
}
