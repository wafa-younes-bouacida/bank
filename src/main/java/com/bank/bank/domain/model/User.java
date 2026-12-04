package com.bank.bank.domain.model;

public record User (
        Integer idUser,
        String login,
        String password,
        String clientId

){
}
