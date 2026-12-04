package com.motocore.api.maintenance;

import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class MaintenanceRepository {
    private final JdbcTemplate jdbcTemplate;

    public MaintenanceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MaintenanceRecord> findAll(long motorcycleId, UUID ownerId) {
        return jdbcTemplate.query(
                "SELECT m.id, m.motorcycle_id, m.category, m.description, m.service_date, "
                        + "m.odometer_km, m.cost FROM maintenance_records m "
                        + "JOIN motorcycles v ON v.id = m.motorcycle_id "
                        + "WHERE m.motorcycle_id = ? AND v.user_id = ? ORDER BY m.service_date DESC, m.id DESC",
                this::mapRow, motorcycleId, ownerId.toString());
    }

    public Optional<MaintenanceRecord> findOne(long id, long motorcycleId, UUID ownerId) {
        return jdbcTemplate.query(
                "SELECT m.id, m.motorcycle_id, m.category, m.description, m.service_date, "
                        + "m.odometer_km, m.cost FROM maintenance_records m "
                        + "JOIN motorcycles v ON v.id = m.motorcycle_id "
                        + "WHERE m.id = ? AND m.motorcycle_id = ? AND v.user_id = ?",
                this::mapRow, id, motorcycleId, ownerId.toString()).stream().findFirst();
    }

    public MaintenanceRecord create(long motorcycleId, UUID ownerId, MaintenanceRequest request) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO maintenance_records "
                            + "(motorcycle_id, category, description, service_date, odometer_km, cost) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, motorcycleId);
            statement.setString(2, request.category().trim());
            statement.setString(3, request.description().trim());
            statement.setObject(4, request.serviceDate());
            statement.setInt(5, request.odometerKm());
            statement.setBigDecimal(6, request.cost());
            return statement;
        }, keyHolder);
        Number id = keyHolder.getKey();
        if (id == null) {
            throw new IllegalStateException("The database did not return the new maintenance record ID.");
        }
        return findOne(id.longValue(), motorcycleId, ownerId)
                .orElseThrow(() -> new IllegalStateException("The new maintenance record could not be loaded."));
    }

    public boolean update(long id, long motorcycleId, UUID ownerId, MaintenanceRequest request) {
        return jdbcTemplate.update(
                "UPDATE maintenance_records SET category = ?, description = ?, service_date = ?, "
                        + "odometer_km = ?, cost = ? WHERE id = ? AND motorcycle_id = ? "
                        + "AND EXISTS (SELECT 1 FROM motorcycles WHERE id = ? AND user_id = ?)",
                request.category().trim(),
                request.description().trim(),
                request.serviceDate(),
                request.odometerKm(),
                request.cost(),
                id,
                motorcycleId,
                motorcycleId,
                ownerId.toString()) == 1;
    }

    public boolean delete(long id, long motorcycleId, UUID ownerId) {
        return jdbcTemplate.update(
                "DELETE FROM maintenance_records WHERE id = ? AND motorcycle_id = ? "
                        + "AND EXISTS (SELECT 1 FROM motorcycles WHERE id = ? AND user_id = ?)",
                id, motorcycleId, motorcycleId, ownerId.toString()) == 1;
    }

    private MaintenanceRecord mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new MaintenanceRecord(
                rs.getLong("id"),
                rs.getLong("motorcycle_id"),
                rs.getString("category"),
                rs.getString("description"),
                rs.getDate("service_date").toLocalDate(),
                rs.getInt("odometer_km"),
                rs.getBigDecimal("cost"));
    }
}
