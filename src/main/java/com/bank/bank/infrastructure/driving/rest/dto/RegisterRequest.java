package com.bank.bank.infrastructure.driving.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 25) String login,
        @NotBlank @Size(min = 8) String password,
        @NotBlank @Size(max = 30) String firstName,
        @NotBlank @Size(max = 30) String lastName
) {
}
