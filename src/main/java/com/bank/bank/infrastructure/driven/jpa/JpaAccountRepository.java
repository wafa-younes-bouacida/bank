package com.bank.bank.infrastructure.driven.jpa;

import com.bank.bank.domain.exception.ClientNotFoundException;
import com.bank.bank.domain.model.Account;
import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.ClientId;
import com.bank.bank.domain.model.IdC;
import com.bank.bank.domain.port.ClientRepository;
import com.bank.bank.domain.port.driven.AccountRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaAccountRepository implements AccountRepository {

    private final JpaAccountSpringRepository jpaAccountSpringRepository;
    private final ClientRepository clientRepository;

    public JpaAccountRepository(
            JpaAccountSpringRepository jpaAccountSpringRepository,
            ClientRepository clientRepository
    ) {
        this.jpaAccountSpringRepository = jpaAccountSpringRepository;
        this.clientRepository = clientRepository;
    }

    @Override
    public List<Account> findAllAccount(ClientId clientId) {
        return jpaAccountSpringRepository
                .findAllByClientId(clientId.value())
                .stream()
                .map(accountEntity -> {
                    Client client = clientRepository.findById(new ClientId(accountEntity.clientId));
                    if (client == null) {
                        throw new ClientNotFoundException("Client introuvable");
                    }

                    return new Account(
                            new IdC(accountEntity.id),
                            client,
                            accountEntity.solde,
                            accountEntity.type_account,
                            accountEntity.nom_account
                    );
                })
                .toList();
    }

    @Override
    public Account saveAccount(Account account) {
        AccountEntity accountEntity = new AccountEntity();
        accountEntity.id = account.idC().value();
        accountEntity.clientId = account.clientC().id().value();
        accountEntity.solde = account.solde();
        accountEntity.type_account = account.typeCompte();
        accountEntity.nom_account = account.nomC();

        jpaAccountSpringRepository.save(accountEntity);
        return account;
    }
}
