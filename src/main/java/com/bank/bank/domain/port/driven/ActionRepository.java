package com.bank.bank.domain.port.driven;

import com.bank.bank.domain.model.Action;

import java.util.List;

public interface ActionRepository {
    List<Action> findAllActions();
}
