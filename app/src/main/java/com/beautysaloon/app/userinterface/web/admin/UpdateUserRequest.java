package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.application.user.UpdateUserCommand;
import com.beautysaloon.app.domain.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    @Email String email,
    String firstName,
    String lastName,
    @Size(min = 8, max = 72) String password,
    Role role,
    Boolean active) {

  public UpdateUserCommand toCommand() {
    return new UpdateUserCommand(email, firstName, lastName, password, role, active);
  }
}
