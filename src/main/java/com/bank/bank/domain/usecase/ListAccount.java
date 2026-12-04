package com.bank.bank.domain.usecase;

import com.bank.bank.domain.model.Account;
import com.bank.bank.domain.model.ClientId;
import com.bank.bank.domain.port.driven.AccountRepository;
import java.util.List;

public class ListAccount {
    public final AccountRepository accountRepository;

    public ListAccount(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<Account> execute(ClientId clientId) {
        return accountRepository.findAllAccount(clientId);
    }
}
