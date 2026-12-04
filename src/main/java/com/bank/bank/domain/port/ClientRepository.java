package com.bank.bank.domain.port;

import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.ClientId;

import java.util.List;

public interface ClientRepository {
    List<Client> findAll();

    Client save(Client client);
    boolean existsBy(String firstName,String lastName);
    boolean existsById(ClientId id);
    Client findById(ClientId id);


}
