package com.beautysaloon.app.application.user;

/** Port for password hashing, implemented in the infrastructure security layer. */
public interface PasswordHasher {

  String hash(String rawPassword);

  boolean matches(String rawPassword, String passwordHash);
}
