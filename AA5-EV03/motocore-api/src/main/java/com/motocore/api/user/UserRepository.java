package com.motocore.api.user;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<UserAccount> findByEmail(String email) {
        return jdbcTemplate.query(
                "SELECT id, full_name, email, password_hash FROM users WHERE email = ?",
                (rs, rowNum) -> new UserAccount(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("password_hash")),
                email).stream().findFirst();
    }

    public Optional<UserAccount> findById(UUID id) {
        return jdbcTemplate.query(
                "SELECT id, full_name, email, password_hash FROM users WHERE id = ?",
                (rs, rowNum) -> new UserAccount(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("password_hash")),
                id.toString()).stream().findFirst();
    }

    public void create(UserAccount user) {
        jdbcTemplate.update(
                "INSERT INTO users (id, full_name, email, password_hash) VALUES (?, ?, ?, ?)",
                user.id().toString(), user.fullName(), user.email(), user.passwordHash());
    }
}
