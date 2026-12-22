package com.beautysaloon.app.infrastructure.persistence.jpa;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface SpringDataAiAccountRepository
    extends JpaRepository<JpaAiAccountEntity, Long>, JpaSpecificationExecutor<JpaAiAccountEntity> {

  Optional<JpaAiAccountEntity> findByNameIgnoreCase(String name);

  boolean existsByNameIgnoreCase(String name);
}
