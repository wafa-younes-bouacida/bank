package com.bank.bank.infrastructure.driven.jpa;

import com.bank.bank.domain.model.User;
import com.bank.bank.domain.port.driven.UserRepository;
import org.springframework.stereotype.Repository;

@Repository
public class JpaUserRepository implements UserRepository {
private final JpaUserSpringRepository jpaUserSpringRepository;
public JpaUserRepository(JpaUserSpringRepository jpaUserSpringRepository) {
    this.jpaUserSpringRepository = jpaUserSpringRepository;
}

    @Override
    public User findByUserId(Integer idUser) {
        UserEntity entity = jpaUserSpringRepository.findById(idUser).orElse(null);
        if (entity == null) {
            return null;
        }

        return new User(
                entity.getIdUser(),
                entity.getLogin(),
                entity.getPassword(),
                entity.getClientId()

        );
    }

    @Override
    public User saveUser(User user) {
        UserEntity entity = new UserEntity();

        entity.setLogin(user.login());
        entity.setPassword(user.password());
        entity.setClientId(user.clientId());

        UserEntity savedEntity = jpaUserSpringRepository.save(entity);

        return new User(
                savedEntity.getIdUser(),
                savedEntity.getLogin(),
                savedEntity.getPassword(),
                savedEntity.getClientId()
        );
    }

    @Override
    public User findByLogin(String login) {
        UserEntity entity = jpaUserSpringRepository.findByLogin(login);

        if (entity == null) {
            return null;
        }

        return new User(
                entity.getIdUser(),
                entity.getLogin(),
                entity.getPassword(),
                entity.getClientId()
        );
    }
}
