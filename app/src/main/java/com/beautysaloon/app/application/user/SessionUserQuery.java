package com.beautysaloon.app.application.user;

import com.beautysaloon.app.domain.user.Role;
import com.beautysaloon.app.domain.user.UserRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Read model for the currently authenticated user. */
@Service
public class SessionUserQuery {

  private final UserRepository userRepository;

  public SessionUserQuery(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public Optional<SessionUser> byEmail(String email) {
    return userRepository
        .findByEmailIgnoreCase(email)
        .filter(user -> user.isActive())
        .map(
            user ->
                new SessionUser(
                    user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole()));
  }

  public record SessionUser(String email, String firstName, String lastName, Role role) {}
}
