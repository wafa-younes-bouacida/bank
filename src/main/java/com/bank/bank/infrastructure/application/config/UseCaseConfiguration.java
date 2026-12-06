package com.bank.bank.infrastructure.application.config;

import com.bank.bank.domain.port.ClientRepository;
import com.bank.bank.domain.port.driven.ActionRepository;
import com.bank.bank.domain.port.driven.AccountRepository;
import com.bank.bank.domain.usecase.CreateAccount;
import com.bank.bank.domain.usecase.CreateClient;
import com.bank.bank.domain.usecase.ListAccount;
import com.bank.bank.domain.usecase.ListeActions;
import com.bank.bank.domain.usecase.ListeClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
@Configuration
public class UseCaseConfiguration {

    @Bean
    public CreateClient createClient(ClientRepository clientRepository) {
        return new CreateClient(clientRepository);
    }

    @Bean
    public ListeClient listClients(ClientRepository clientRepository) {
        return new ListeClient(clientRepository);
    }
    @Bean
    public CreateAccount createAccount(AccountRepository accountRepository , ClientRepository clientRepository) {return new CreateAccount(accountRepository,clientRepository);}
    @Bean
    public ListAccount listAccount(AccountRepository accountRepository){return new ListAccount(accountRepository);}

    @Bean
    public ListeActions listeActions(ActionRepository actionRepository) {
        return new ListeActions(actionRepository);
    }
}
