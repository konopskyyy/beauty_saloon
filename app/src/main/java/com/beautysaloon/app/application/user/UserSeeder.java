package com.beautysaloon.app.application.user;

import com.beautysaloon.app.domain.user.Role;
import com.beautysaloon.app.domain.user.User;
import com.beautysaloon.app.domain.user.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

/** Idempotently seeds a set of users; used by fixtures and the CLI. */
@Service
public class UserSeeder {

  private final UserRepository userRepository;
  private final PasswordHasher passwordHasher;
  private final Clock clock;

  public UserSeeder(UserRepository userRepository, PasswordHasher passwordHasher, Clock clock) {
    this.userRepository = userRepository;
    this.passwordHasher = passwordHasher;
    this.clock = clock;
  }

  public int seed(List<FixtureUser> fixtures) {
    Instant now = Instant.now(clock);
    int created = 0;
    for (FixtureUser fixture : fixtures) {
      if (!userRepository.existsByEmailIgnoreCase(fixture.email())) {
        userRepository.save(
            User.newUser(
                fixture.email(),
                fixture.firstName(),
                fixture.lastName(),
                passwordHasher.hash(fixture.password()),
                fixture.role(),
                true,
                now));
        created++;
      }
    }
    return created;
  }

  public record FixtureUser(
      String email, String firstName, String lastName, String password, Role role) {}
}
