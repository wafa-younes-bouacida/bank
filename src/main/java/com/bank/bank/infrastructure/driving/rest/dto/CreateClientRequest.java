package com.bank.bank.infrastructure.driving.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
@Schema(description = "Creation d'un client")
public record CreateClientRequest(
        @Schema(description = "prenom client")
        @NotBlank String firstName,
        @Schema(description = "nom client")
        @NotBlank String lastName) {




}
