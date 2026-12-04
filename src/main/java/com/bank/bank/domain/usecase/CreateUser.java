package com.bank.bank.domain.usecase;

import com.bank.bank.domain.model.User;
import com.bank.bank.domain.port.driven.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class CreateUser {
private final UserRepository userRepository;

public CreateUser(UserRepository userRepository ) {
    this.userRepository = userRepository;
}
public User execute( String login , String password , String clientId) {
    User user = new User(null, login, password, clientId);
    return userRepository.saveUser(user);
}
}
