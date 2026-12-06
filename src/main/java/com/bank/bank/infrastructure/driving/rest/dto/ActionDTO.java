package com.bank.bank.infrastructure.driving.rest.dto;

import java.math.BigDecimal;

public record ActionDTO(
        String id,
        String nom,
        String symbole,
        BigDecimal prix
) {
}
