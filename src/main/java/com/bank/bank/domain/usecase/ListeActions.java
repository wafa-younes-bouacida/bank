package com.bank.bank.domain.usecase;

import com.bank.bank.domain.model.Action;
import com.bank.bank.domain.port.driven.ActionRepository;

import java.util.List;

public class ListeActions {

    private final ActionRepository actionRepository;

    public ListeActions(ActionRepository actionRepository) {
        this.actionRepository = actionRepository;
    }

    public List<Action> execute() {
        return actionRepository.findAllActions();
    }
}
