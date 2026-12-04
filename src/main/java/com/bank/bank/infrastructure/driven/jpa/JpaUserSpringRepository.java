package com.bank.bank.infrastructure.driven.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaUserSpringRepository extends JpaRepository<UserEntity,Integer> {
    UserEntity findByLogin(String login);

    boolean existsByLogin(String login);

}
