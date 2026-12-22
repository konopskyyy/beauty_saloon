package com.beautysaloon.app.domain.user;

import java.time.Instant;
import java.util.Objects;

/** User aggregate root. Framework-independent domain entity. */
public class User {

  private Long id;
  private String email;
  private String firstName;
  private String lastName;
  private String passwordHash;
  private Role role;
  private boolean active;
  private Instant createdAt;

  public User(
      Long id,
      String email,
      String firstName,
      String lastName,
      String passwordHash,
      Role role,
      boolean active,
      Instant createdAt) {
    this.id = id;
    this.email = Objects.requireNonNull(email);
    this.firstName = Objects.requireNonNull(firstName);
    this.lastName = Objects.requireNonNull(lastName);
    this.passwordHash = Objects.requireNonNull(passwordHash);
    this.role = Objects.requireNonNull(role);
    this.active = active;
    this.createdAt = Objects.requireNonNull(createdAt);
  }

  public static User newUser(
      String email,
      String firstName,
      String lastName,
      String passwordHash,
      Role role,
      boolean active,
      Instant createdAt) {
    return new User(null, email, firstName, lastName, passwordHash, role, active, createdAt);
  }

  public Long getId() {
    return id;
  }

  public void assignId(Long id) {
    this.id = id;
  }

  public String getEmail() {
    return email;
  }

  public void changeEmail(String email) {
    this.email = Objects.requireNonNull(email);
  }

  public String getFirstName() {
    return firstName;
  }

  public void changeName(String firstName, String lastName) {
    this.firstName = Objects.requireNonNull(firstName);
    this.lastName = Objects.requireNonNull(lastName);
  }

  public String getLastName() {
    return lastName;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public void changePasswordHash(String passwordHash) {
    this.passwordHash = Objects.requireNonNull(passwordHash);
  }

  public Role getRole() {
    return role;
  }

  public void changeRole(Role role) {
    this.role = Objects.requireNonNull(role);
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
