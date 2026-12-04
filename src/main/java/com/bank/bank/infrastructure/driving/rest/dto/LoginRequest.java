package com.bank.bank.infrastructure.driving.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest (@NotBlank String login, @NotBlank String password) {
}
