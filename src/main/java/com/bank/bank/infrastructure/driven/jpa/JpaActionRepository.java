package com.bank.bank.infrastructure.driven.jpa;

import com.bank.bank.domain.model.Action;
import com.bank.bank.domain.port.driven.ActionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaActionRepository implements ActionRepository {

    private final JpaActionSpringRepository jpaActionSpringRepository;

    public JpaActionRepository(JpaActionSpringRepository jpaActionSpringRepository) {
        this.jpaActionSpringRepository = jpaActionSpringRepository;
    }

    @Override
    public List<Action> findAllActions() {
        return jpaActionSpringRepository.findAll()
                .stream()
                .map(actionEntity -> new Action(
                        actionEntity.id,
                        actionEntity.nom,
                        actionEntity.symbole,
                        actionEntity.prix
                ))
                .toList();
    }
}