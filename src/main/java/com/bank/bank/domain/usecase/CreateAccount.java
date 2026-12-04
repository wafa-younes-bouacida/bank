package com.bank.bank.domain.usecase;

import com.bank.bank.domain.exception.ClientNotFoundException;
import com.bank.bank.domain.model.Account;
import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.IdC;
import com.bank.bank.domain.port.ClientRepository;
import com.bank.bank.domain.port.driven.AccountRepository;
import com.github.f4b6a3.ulid.UlidCreator;

public class CreateAccount {
    public final AccountRepository accountRepository;
    public final ClientRepository clientRepository ;

    public  CreateAccount(AccountRepository accountRepository , ClientRepository clientRepository) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
    }

   public Account execute( Client clientC, float solde, String typeCompte, String nomC) {

       if (clientC == null || !clientRepository.existsById(clientC.id())) {

   throw new ClientNotFoundException("client non trouvé ");
       }
       IdC idC = new IdC(UlidCreator.getUlid().toString());
       Account account = new Account(idC, clientC, solde, typeCompte, nomC);

       return accountRepository.saveAccount(account);
   }
}
