package com.motocore.api.motorcycle;

import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class MotorcycleRepository {
    private final JdbcTemplate jdbcTemplate;

    public MotorcycleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Motorcycle> findAllByUserId(UUID userId) {
        return jdbcTemplate.query(
                "SELECT id, brand, model, model_year, plate, odometer_km "
                        + "FROM motorcycles WHERE user_id = ? ORDER BY id",
                this::mapRow, userId.toString());
    }

    public Optional<Motorcycle> findByIdAndUserId(long id, UUID userId) {
        return jdbcTemplate.query(
                "SELECT id, brand, model, model_year, plate, odometer_km "
                        + "FROM motorcycles WHERE id = ? AND user_id = ?",
                this::mapRow, id, userId.toString()).stream().findFirst();
    }

    public Motorcycle create(UUID userId, MotorcycleRequest request) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO motorcycles "
                            + "(user_id, brand, model, model_year, plate, odometer_km) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, userId.toString());
            statement.setString(2, request.brand().trim());
            statement.setString(3, request.model().trim());
            statement.setInt(4, request.modelYear());
            statement.setString(5, request.plate().trim().toUpperCase(java.util.Locale.ROOT));
            statement.setInt(6, request.odometerKm());
            return statement;
        }, keyHolder);
        Number id = keyHolder.getKey();
        if (id == null) {
            throw new IllegalStateException("The database did not return the new motorcycle ID.");
        }
        return findByIdAndUserId(id.longValue(), userId)
                .orElseThrow(() -> new IllegalStateException("The new motorcycle could not be loaded."));
    }

    public boolean update(long id, UUID userId, MotorcycleRequest request) {
        int changed = jdbcTemplate.update(
                "UPDATE motorcycles SET brand = ?, model = ?, model_year = ?, plate = ?, odometer_km = ? "
                        + "WHERE id = ? AND user_id = ?",
                request.brand().trim(),
                request.model().trim(),
                request.modelYear(),
                request.plate().trim().toUpperCase(java.util.Locale.ROOT),
                request.odometerKm(),
                id,
                userId.toString());
        return changed == 1;
    }

    public boolean delete(long id, UUID userId) {
        return jdbcTemplate.update(
                "DELETE FROM motorcycles WHERE id = ? AND user_id = ?", id, userId.toString()) == 1;
    }

    private Motorcycle mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new Motorcycle(
                rs.getLong("id"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getInt("model_year"),
                rs.getString("plate"),
                rs.getInt("odometer_km"));
    }
}
