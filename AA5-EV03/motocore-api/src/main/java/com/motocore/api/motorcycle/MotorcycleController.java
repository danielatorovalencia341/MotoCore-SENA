package com.motocore.api.motorcycle;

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
@RequestMapping("/api/motorcycles")
public class MotorcycleController {
    private final MotorcycleService service;

    public MotorcycleController(MotorcycleService service) {
        this.service = service;
    }

    @GetMapping
    public List<Motorcycle> findAll(Principal principal) {
        return service.findAll(principal.getName());
    }

    @GetMapping("/{id}")
    public Motorcycle findOne(Principal principal, @PathVariable long id) {
        return service.findOne(principal.getName(), id);
    }

    @PostMapping
    public ResponseEntity<Motorcycle> create(
            Principal principal, @Valid @RequestBody MotorcycleRequest request) {
        Motorcycle motorcycle = service.create(principal.getName(), request);
        return ResponseEntity.created(URI.create("/api/motorcycles/" + motorcycle.id())).body(motorcycle);
    }

    @PutMapping("/{id}")
    public Motorcycle update(
            Principal principal, @PathVariable long id, @Valid @RequestBody MotorcycleRequest request) {
        return service.update(principal.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal, @PathVariable long id) {
        service.delete(principal.getName(), id);
    }
}
