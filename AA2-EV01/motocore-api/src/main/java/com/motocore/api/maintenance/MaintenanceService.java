package com.motocore.api.maintenance;

import com.motocore.api.user.UserRepository;
import com.motocore.api.motorcycle.MotorcycleRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MaintenanceService {
    private final MaintenanceRepository maintenance;
    private final UserRepository users;
    private final MotorcycleRepository motorcycles;

    public MaintenanceService(
            MaintenanceRepository maintenance, UserRepository users, MotorcycleRepository motorcycles) {
        this.maintenance = maintenance;
        this.users = users;
        this.motorcycles = motorcycles;
    }

    public List<MaintenanceRecord> findAll(String email, long motorcycleId) {
        UUID userId = userIdFor(email);
        ensureOwnership(motorcycleId, userId);
        return maintenance.findAll(motorcycleId, userId);
    }

    public MaintenanceRecord create(String email, long motorcycleId, MaintenanceRequest request) {
        UUID userId = userIdFor(email);
        ensureOwnership(motorcycleId, userId);
        return maintenance.create(motorcycleId, userId, request);
    }

    public MaintenanceRecord update(
            String email, long motorcycleId, long id, MaintenanceRequest request) {
        UUID userId = userIdFor(email);
        maintenance.findOne(id, motorcycleId, userId).orElseThrow(this::notFound);
        maintenance.update(id, motorcycleId, userId, request);
        return maintenance.findOne(id, motorcycleId, userId).orElseThrow(this::notFound);
    }

    public void delete(String email, long motorcycleId, long id) {
        if (!maintenance.delete(id, motorcycleId, userIdFor(email))) {
            throw notFound();
        }
    }

    private void ensureOwnership(long motorcycleId, UUID userId) {
        if (motorcycles.findByIdAndUserId(motorcycleId, userId).isEmpty()) {
            throw notFound();
        }
    }

    private UUID userIdFor(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account no longer exists."))
                .id();
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance record or motorcycle not found.");
    }
}
