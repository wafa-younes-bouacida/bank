package com.bank.bank.domain.model;

import java.math.BigDecimal;

public record Action(
        String id,
        String nom,
        String symbole,
        BigDecimal prix
) {
    public Action {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is null or empty");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("nom is null or empty");
        }
        if (symbole == null || symbole.isBlank()) {
            throw new IllegalArgumentException("symbole is null or empty");
        }
        if (prix == null || prix.signum() <= 0) {
            throw new IllegalArgumentException("prix must be greater than zero");
        }
    }
}
