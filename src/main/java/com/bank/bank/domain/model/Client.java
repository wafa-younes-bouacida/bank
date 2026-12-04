package com.bank.bank.domain.model;
import com.bank.bank.domain.model.ClientId;
public record Client(
        ClientId id,
        String firstName,
        String lastName
) {
    public Client{
        if (firstName ==null ||firstName.isBlank() ||lastName ==null || lastName.isBlank() ) {
            throw new IllegalArgumentException("firstName or lastName is null or empty");
        }
        if (id ==null) {
            throw new IllegalArgumentException("id is null ");
        }



}}