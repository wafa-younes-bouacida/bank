package com.bank.bank.infrastructure.driven.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaAccountSpringRepository extends JpaRepository<AccountEntity, String> {
    List<AccountEntity> findAllByClientId(String clientId);
    boolean existsByClientId(String clientId);
   

}
