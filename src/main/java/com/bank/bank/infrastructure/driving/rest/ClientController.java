package com.bank.bank.infrastructure.driving.rest;

import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.ClientId;
import com.bank.bank.domain.port.ClientRepository;
import com.bank.bank.domain.usecase.CreateClient;
import com.bank.bank.infrastructure.driving.rest.dto.ClientDTO;
import com.bank.bank.infrastructure.driving.rest.dto.CreateClientRequest;
import com.bank.bank.infrastructure.driving.rest.security.SecurityUtile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
@Tag(
        name = "Clients",
        description = "API de gestion des clients bancaires"
)
@RequestMapping("/api/clients")
public class ClientController {

    private final CreateClient createClient;
    private final ClientRepository clientRepository;

    public ClientController(CreateClient createClient, ClientRepository clientRepository) {
        this.createClient = createClient;
        this.clientRepository = clientRepository;
    }

    @GetMapping
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Le client connecte est retourne correctement"),
            @ApiResponse(responseCode = "500", description = "Une erreur interne est survenue")
    })
    @Operation(summary = "Recuperer le client connecte", description = "Retourne uniquement le client associe au JWT")
    public List<ClientDTO> getClients() {
        return List.of(getCurrentClient());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDTO createClient(@Valid @RequestBody CreateClientRequest request) {
        Client client = createClient.execute(request.firstName(), request.lastName());
        return new ClientDTO(
                client.id().value(),
                client.firstName(),
                client.lastName()
        );
    }

    @GetMapping("/me")
    public ClientDTO getCurrentClient() {
        String clientId = SecurityUtile.extractId();
        Client client = clientRepository.findById(new ClientId(clientId));

        if (client == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable");
        }

        return new ClientDTO(
                client.id().value(),
                client.firstName(),
                client.lastName()
        );
    }
}
