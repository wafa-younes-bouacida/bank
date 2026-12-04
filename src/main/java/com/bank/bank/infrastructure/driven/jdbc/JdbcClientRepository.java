
package com.bank.bank.infrastructure.driven.jdbc;

import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.ClientId;
import com.bank.bank.domain.port.ClientRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcClientRepository implements ClientRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcClientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Client> MAPPER = (rs, rowNum) -> {
        return new Client(
                new ClientId(rs.getString("id")),
                rs.getString("firstName"),
                rs.getString("lastName")
        );
    };

    @Override
    public List<Client> findAll() {
        return jdbcTemplate.query("SELECT * FROM client", MAPPER);
    }

    @Override
    public Client save(Client client) {
        String sql = "INSERT INTO client (id, \"firstName\", \"lastName\") VALUES (?, ?, ?)";

        jdbcTemplate.update(
                sql,
                client.id().value(),
                client.firstName(),
                client.lastName()
        );

        return client;
    }

    @Override
    public boolean existsBy(String firstName, String lastName) {
        String sql = "SELECT COUNT(*) FROM client WHERE \"firstName\" = ? AND \"lastName\" = ?";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, firstName, lastName
        );

        return count != null && count > 0;
    }

    @Override
    public boolean existsById(ClientId id) {
        String sql = "SELECT COUNT(*) FROM client WHERE id = ?";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, id.value()
        );

        return count != null && count > 0;
    }

    @Override
    public Client findById(ClientId id) {
        String sql = "SELECT * FROM client WHERE id = ?";

        List<Client> clients = jdbcTemplate.query(
                sql,
                MAPPER,
                id.value()
        );

        return clients.isEmpty() ? null : clients.get(0);
    }
}
