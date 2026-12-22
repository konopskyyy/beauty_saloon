package com.beautysaloon.app.infrastructure.persistence.jpa;

import com.beautysaloon.app.domain.user.Role;
import com.beautysaloon.app.domain.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "users")
public class JpaUserEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 254)
  private String email;

  @Column(nullable = false, length = 100)
  private String firstName;

  @Column(nullable = false, length = 100)
  private String lastName;

  @Column(name = "password_hash", nullable = false, length = 100)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Role role;

  @Column(nullable = false)
  private boolean active = true;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  protected JpaUserEntity() {}

  public Long getId() {
    return id;
  }

  public static JpaUserEntity fromDomain(User user) {
    JpaUserEntity entity = new JpaUserEntity();
    entity.id = user.getId();
    entity.email = user.getEmail();
    entity.firstName = user.getFirstName();
    entity.lastName = user.getLastName();
    entity.passwordHash = user.getPasswordHash();
    entity.role = user.getRole();
    entity.active = user.isActive();
    entity.createdAt = user.getCreatedAt();
    return entity;
  }

  public User toDomain() {
    return new User(id, email, firstName, lastName, passwordHash, role, active, createdAt);
  }
}
