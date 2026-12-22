package com.beautysaloon.app.application.user;

import com.beautysaloon.app.domain.user.AdminSelfModificationException;
import com.beautysaloon.app.domain.user.DuplicateEmailException;
import com.beautysaloon.app.domain.user.Role;
import com.beautysaloon.app.domain.user.User;
import com.beautysaloon.app.domain.user.UserNotFoundException;
import com.beautysaloon.app.domain.user.UserRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class AdminUserService {

  private final UserRepository userRepository;
  private final PasswordHasher passwordHasher;
  private final Clock clock;

  public AdminUserService(
      UserRepository userRepository, PasswordHasher passwordHasher, Clock clock) {
    this.userRepository = userRepository;
    this.passwordHasher = passwordHasher;
    this.clock = clock;
  }

  public User create(CreateUserCommand command) {
    String email = normalize(command.email());
    if (userRepository.existsByEmailIgnoreCase(email)) {
      throw new DuplicateEmailException(email);
    }
    User user =
        User.newUser(
            email,
            command.firstName().trim(),
            command.lastName().trim(),
            passwordHasher.hash(command.password()),
            command.role(),
            command.active(),
            Instant.now(clock));
    return userRepository.save(user);
  }

  public User update(Long id, UpdateUserCommand command, String actingUserEmail) {
    User user = requireUser(id);
    boolean removingOwnAdminAccess =
        user.getEmail().equalsIgnoreCase(actingUserEmail)
            && ((command.role() != null && command.role() != Role.ADMIN)
                || Boolean.FALSE.equals(command.active()));
    if (removingOwnAdminAccess) {
      throw new AdminSelfModificationException("You cannot remove your own admin privileges");
    }
    if (command.email() != null && !command.email().isBlank()) {
      String email = normalize(command.email());
      if (!email.equalsIgnoreCase(user.getEmail())
          && userRepository.existsByEmailIgnoreCase(email)) {
        throw new DuplicateEmailException(email);
      }
      user.changeEmail(email);
    }
    if (command.firstName() != null && !command.firstName().isBlank()) {
      user.changeName(command.firstName().trim(), user.getLastName());
    }
    if (command.lastName() != null && !command.lastName().isBlank()) {
      user.changeName(user.getFirstName(), command.lastName().trim());
    }
    if (command.password() != null && !command.password().isBlank()) {
      user.changePasswordHash(passwordHasher.hash(command.password()));
    }
    if (command.role() != null) {
      user.changeRole(command.role());
    }
    if (command.active() != null) {
      user.setActive(command.active());
    }
    return userRepository.save(user);
  }

  public User delete(Long id, String actingUserEmail) {
    User user = requireUser(id);
    if (user.getEmail().equalsIgnoreCase(actingUserEmail)) {
      throw new AdminSelfModificationException("You cannot delete your own account");
    }
    userRepository.delete(user);
    return user;
  }

  public User getById(Long id) {
    return requireUser(id);
  }

  private User requireUser(Long id) {
    return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
  }

  private static String normalize(String email) {
    return email.trim();
  }
}
