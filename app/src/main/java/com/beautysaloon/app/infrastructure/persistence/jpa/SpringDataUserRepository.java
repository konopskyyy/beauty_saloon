package com.beautysaloon.app.infrastructure.persistence.jpa;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface SpringDataUserRepository
    extends JpaRepository<JpaUserEntity, Long>, JpaSpecificationExecutor<JpaUserEntity> {

  Optional<JpaUserEntity> findByEmailIgnoreCase(String email);

  boolean existsByEmailIgnoreCase(String email);
}
