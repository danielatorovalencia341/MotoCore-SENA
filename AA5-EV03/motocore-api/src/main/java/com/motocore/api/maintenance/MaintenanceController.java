package com.motocore.api.maintenance;

import jakarta.validation.Valid;
import java.net.URI;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/motorcycles/{motorcycleId}/maintenance")
public class MaintenanceController {
    private final MaintenanceService service;

    public MaintenanceController(MaintenanceService service) {
        this.service = service;
    }

    @GetMapping
    public List<MaintenanceRecord> findAll(Principal principal, @PathVariable long motorcycleId) {
        return service.findAll(principal.getName(), motorcycleId);
    }

    @PostMapping
    public ResponseEntity<MaintenanceRecord> create(
            Principal principal,
            @PathVariable long motorcycleId,
            @Valid @RequestBody MaintenanceRequest request) {
        MaintenanceRecord record = service.create(principal.getName(), motorcycleId, request);
        return ResponseEntity.created(URI.create(
                "/api/motorcycles/" + motorcycleId + "/maintenance/" + record.id())).body(record);
    }

    @PutMapping("/{id}")
    public MaintenanceRecord update(
            Principal principal,
            @PathVariable long motorcycleId,
            @PathVariable long id,
            @Valid @RequestBody MaintenanceRequest request) {
        return service.update(principal.getName(), motorcycleId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal, @PathVariable long motorcycleId, @PathVariable long id) {
        service.delete(principal.getName(), motorcycleId, id);
    }
}
