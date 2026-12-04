package com.bank.bank.infrastructure.driving.rest.dto;

import com.bank.bank.domain.model.Client;

public record AccountDto(String idC ,
                         Client clientC,
                         float solde ,
                         String typeCompte,
                         String nomC ) {
}
