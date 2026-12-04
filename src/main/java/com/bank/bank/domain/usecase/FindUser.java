package com.bank.bank.domain.usecase;

import com.bank.bank.domain.model.User;
import com.bank.bank.domain.port.driven.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class FindUser {
    private final UserRepository userRepository;
    public FindUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User findUser(Integer idUser) {
        return userRepository.findByUserId(idUser);
    }

    public User findUserByLogin(String login) {
        return userRepository.findByLogin(login);
    }
}
