
package com.bank.bank.domain.usecase;

import com.bank.bank.domain.exception.ClientAlreadyExistsException;
import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.ClientId;
import com.bank.bank.domain.port.ClientRepository;
import com.github.f4b6a3.ulid.UlidCreator;

public class CreateClient {

    private final ClientRepository clientRepository;


    public CreateClient(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Client execute(String firstName, String lastName) {

        if (clientRepository.existsBy(firstName, lastName)) {
           throw new ClientAlreadyExistsException("Client already exists");
        }

        ClientId clientId = new ClientId(UlidCreator.getUlid().toString());


        Client client = new Client(clientId, firstName, lastName);

        return clientRepository.save(client);
    }
}
