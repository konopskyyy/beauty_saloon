package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.application.user.CreateUserCommand;
import com.beautysaloon.app.domain.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
    @NotBlank @Email String email,
    @NotBlank String firstName,
    @NotBlank String lastName,
    @NotBlank @Size(min = 8, max = 72) String password,
    @NotNull Role role,
    @NotNull Boolean active) {

  public CreateUserCommand toCommand() {
    return new CreateUserCommand(
        email, firstName, lastName, password, role, Boolean.TRUE.equals(active));
  }
}
