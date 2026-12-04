package com.bank.bank.infrastructure.driving.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthResponse (@NotBlank String token , String login , String clientId) {

}
