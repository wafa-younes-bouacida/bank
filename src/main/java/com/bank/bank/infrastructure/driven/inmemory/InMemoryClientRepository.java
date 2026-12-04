package com.bank.bank.infrastructure.driven.inmemory;
import java.util.ArrayList;
import java.util.List;
import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.ClientId;
import com.bank.bank.domain.port.ClientRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


public class InMemoryClientRepository implements ClientRepository {
    private final List<Client> clients = new ArrayList<>();
    @Override
    public List<Client> findAll(){
        return clients;
    }
    @Override
    public Client save(Client client) {
        clients.add(client);
        return client;
    }
    @Override
    public boolean existsBy(String firstName,String lastName){
        return clients.stream().anyMatch(client ->
                client.firstName().equals(firstName)
                        && client.lastName().equals(lastName)
        );

    }

    @Override
    public boolean existsById(ClientId id) {
        return false;
    }

    @Override
    public Client findById(ClientId id) {
        return null;
    }


}
