package com.bank.bank.domain.model;

public record IdC(String value){
    public IdC {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("L'identifiant est obligatoire");
        }
    }
}
