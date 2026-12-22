package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.domain.user.Role;
import com.beautysaloon.app.domain.user.User;
import java.time.Instant;

public record UserResponse(
    Long id,
    String email,
    String firstName,
    String lastName,
    Role role,
    boolean active,
    Instant createdAt) {

  public static UserResponse from(User user) {
    return new UserResponse(
        user.getId(),
        user.getEmail(),
        user.getFirstName(),
        user.getLastName(),
        user.getRole(),
        user.isActive(),
        user.getCreatedAt());
  }
}
