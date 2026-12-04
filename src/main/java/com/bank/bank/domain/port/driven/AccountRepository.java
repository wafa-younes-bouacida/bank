package com.bank.bank.domain.port.driven;

import com.bank.bank.domain.model.Account;
import com.bank.bank.domain.model.ClientId;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface AccountRepository {


    List<Account> findAllAccount(ClientId clientId);
    Account saveAccount(Account account);

}
