package com.bank.bank.infrastructure.driving.rest;

import com.bank.bank.domain.model.Account;
import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.ClientId;
import com.bank.bank.domain.port.ClientRepository;
import com.bank.bank.domain.usecase.CreateAccount;
import com.bank.bank.domain.usecase.ListAccount;
import com.bank.bank.infrastructure.driving.rest.dto.AccountDto;
import com.bank.bank.infrastructure.driving.rest.dto.CreateAccountRequest;
import com.bank.bank.infrastructure.driving.rest.security.SecurityUtile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/Account")
public class AccountController {
    private final CreateAccount createAccount;
    private final ListAccount listAccount;
    private final ClientRepository clientRepository;


    public AccountController(CreateAccount createAccount , ListAccount listAccount, ClientRepository clientRepository) {
        this.createAccount = createAccount;
        this.listAccount = listAccount;
        this.clientRepository = clientRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDto createAccount(@RequestBody CreateAccountRequest request) {
        var client = clientRepository.findById(new ClientId(SecurityUtile.extractId()));
        if (client == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable");
        }
        Account account = createAccount.execute(
                client,
                request.solde() ,
                request.typeCompte(),
                request.nomC()

        );


     return new AccountDto(account.idC().value(),
             account.clientC(),
             account.solde() ,
             account.typeCompte(),
             account.nomC()
     );
 }
    @GetMapping
    public List<Account> getAccounts() {
        String clientId = SecurityUtile.extractId();
        return listAccount.execute(new ClientId(clientId));
    }
}
