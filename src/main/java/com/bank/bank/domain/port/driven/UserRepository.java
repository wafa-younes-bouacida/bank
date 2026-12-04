package com.bank.bank.domain.port.driven;

import com.bank.bank.domain.model.User;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository {
   User findByUserId(Integer idUser);
   User saveUser(User user);
   User findByLogin(String login);

}
