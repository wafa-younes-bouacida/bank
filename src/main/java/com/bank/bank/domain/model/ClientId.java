package com.bank.bank.domain.model;

public record ClientId(String value) {

    public ClientId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("L'identifiant est obligatoire");
        }
    }
}