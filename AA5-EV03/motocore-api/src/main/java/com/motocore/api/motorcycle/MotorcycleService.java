package com.motocore.api.motorcycle;

import com.motocore.api.user.UserRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MotorcycleService {
    private final MotorcycleRepository motorcycles;
    private final UserRepository users;

    public MotorcycleService(MotorcycleRepository motorcycles, UserRepository users) {
        this.motorcycles = motorcycles;
        this.users = users;
    }

    public List<Motorcycle> findAll(String email) {
        return motorcycles.findAllByUserId(userIdFor(email));
    }

    public Motorcycle findOne(String email, long motorcycleId) {
        return motorcycles.findByIdAndUserId(motorcycleId, userIdFor(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Motorcycle not found."));
    }

    public Motorcycle create(String email, MotorcycleRequest request) {
        try {
            return motorcycles.create(userIdFor(email), request);
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A motorcycle with this plate already exists.");
        }
    }

    public Motorcycle update(String email, long motorcycleId, MotorcycleRequest request) {
        UUID userId = userIdFor(email);
        if (motorcycles.findByIdAndUserId(motorcycleId, userId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Motorcycle not found.");
        }
        motorcycles.update(motorcycleId, userId, request);
        return findOne(email, motorcycleId);
    }

    public void delete(String email, long motorcycleId) {
        if (!motorcycles.delete(motorcycleId, userIdFor(email))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Motorcycle not found.");
        }
    }

    private UUID userIdFor(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account no longer exists."))
                .id();
    }
}
