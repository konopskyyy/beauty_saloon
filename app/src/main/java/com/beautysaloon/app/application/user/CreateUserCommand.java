package com.beautysaloon.app.application.user;

import com.beautysaloon.app.domain.user.Role;

public record CreateUserCommand(
    String email, String firstName, String lastName, String password, Role role, boolean active) {}
