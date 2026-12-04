package com.bank.bank.domain.usecase;

import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.port.ClientRepository;

import java.util.List;

public class ListeClient {
    ClientRepository clientRepository;
    public ListeClient(ClientRepository clientRepository) {

        this.clientRepository = clientRepository;
    }
    public List<Client> execute() {
        return clientRepository.findAll();
    }
}
