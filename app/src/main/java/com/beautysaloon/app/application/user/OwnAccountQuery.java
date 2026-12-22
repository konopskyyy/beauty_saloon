package com.beautysaloon.app.application.user;

import com.beautysaloon.app.domain.user.AccountAccessDeniedException;
import com.beautysaloon.app.domain.user.Role;
import com.beautysaloon.app.domain.user.User;
import com.beautysaloon.app.domain.user.UserNotFoundException;
import com.beautysaloon.app.domain.user.UserRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;

/** Read model exposing only the authenticated user's own account. */
@Service
public class OwnAccountQuery {

  private final UserRepository userRepository;

  public OwnAccountQuery(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public OwnAccount byEmail(String email) {
    return toOwnAccount(requireByEmail(email));
  }

  public OwnAccount byIdForOwner(Long id, String actingUserEmail) {
    User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    if (!user.getEmail().equalsIgnoreCase(actingUserEmail)) {
      throw new AccountAccessDeniedException();
    }
    return toOwnAccount(user);
  }

  private User requireByEmail(String email) {
    return userRepository
        .findByEmailIgnoreCase(email)
        .orElseThrow(() -> new UserNotFoundException(email));
  }

  private static OwnAccount toOwnAccount(User user) {
    return new OwnAccount(
        user.getId(),
        user.getEmail(),
        user.getFirstName(),
        user.getLastName(),
        user.getRole(),
        user.isActive(),
        user.getCreatedAt());
  }

  public record OwnAccount(
      Long id,
      String email,
      String firstName,
      String lastName,
      Role role,
      boolean active,
      Instant createdAt) {}
}
