package com.bank.bank.infrastructure.driven.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaActionSpringRepository extends JpaRepository<ActionEntity, String> {
}
