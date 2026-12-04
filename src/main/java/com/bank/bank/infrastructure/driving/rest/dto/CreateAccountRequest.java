package com.bank.bank.infrastructure.driving.rest.dto;

public record CreateAccountRequest(float solde,
                                   String typeCompte,
                                   String nomC) {
}
