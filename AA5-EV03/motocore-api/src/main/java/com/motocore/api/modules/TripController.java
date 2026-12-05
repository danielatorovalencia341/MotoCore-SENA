package com.motocore.api.modules;

import com.motocore.api.motorcycle.MotorcycleService;
import com.motocore.api.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.security.Principal;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/motorcycles/{motorcycleId}/trips")
public class TripController {
    private final JdbcTemplate jdbc;
    private final MotorcycleService motorcycles;
    private final UserRepository users;
    public TripController(JdbcTemplate jdbc, MotorcycleService motorcycles, UserRepository users) {
        this.jdbc=jdbc; this.motorcycles=motorcycles; this.users=users;
    }
    public record Request(@NotBlank @Size(max=120) String origin, @NotBlank @Size(max=120) String destination, @NotNull LocalDate tripDate, @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal distanceKm, @NotNull @Min(1) Integer durationMinutes) {}
    private final RowMapper<Map<String,Object>> mapper = (rs,n) -> {
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id",rs.getString("id"));
        result.put("origin",rs.getObject("origin",String.class));
        result.put("destination",rs.getObject("destination",String.class));
        result.put("tripDate",rs.getObject("trip_date",LocalDate.class));
        result.put("distanceKm",rs.getObject("distance_km",BigDecimal.class));
        result.put("durationMinutes",rs.getObject("duration_minutes",Integer.class));
        return result;
    };
    // Cada consulta se restringe al propietario autenticado.
    private Map<String,Object> find(long owner, String id) {
        return jdbc.query("SELECT * FROM trips WHERE motorcycle_id=? AND id=?",mapper,owner,id)
            .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @GetMapping public List<Map<String,Object>> list(Principal principal, @PathVariable long motorcycleId) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        return jdbc.query("SELECT * FROM trips WHERE motorcycle_id=? ORDER BY id",mapper,owner);
    }
    @GetMapping("/{id}") public Map<String,Object> get(Principal principal, @PathVariable long motorcycleId, @PathVariable String id) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        return find(owner,id);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> create(Principal principal, @PathVariable long motorcycleId, @Valid @RequestBody Request body) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        String id=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO trips (id,motorcycle_id,origin,destination,trip_date,distance_km,duration_minutes) VALUES (?,?,?,?,?,?,?)",id,owner,body.origin(), body.destination(), body.tripDate(), body.distanceKm(), body.durationMinutes());
        return find(owner,id);
    }
    @PutMapping("/{id}") public Map<String,Object> update(Principal principal, @PathVariable long motorcycleId, @PathVariable String id, @Valid @RequestBody Request body) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        if(jdbc.update("UPDATE trips SET origin=?,destination=?,trip_date=?,distance_km=?,duration_minutes=? WHERE motorcycle_id=? AND id=?",body.origin(), body.destination(), body.tripDate(), body.distanceKm(), body.durationMinutes(),owner,id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return find(owner,id);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal, @PathVariable long motorcycleId, @PathVariable String id) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        if(jdbc.update("DELETE FROM trips WHERE motorcycle_id=? AND id=?",owner,id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
