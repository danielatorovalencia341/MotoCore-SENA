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
@RequestMapping("/api/motorcycles/{motorcycleId}/reminders")
public class ReminderController {
    private final JdbcTemplate jdbc;
    private final MotorcycleService motorcycles;
    private final UserRepository users;
    public ReminderController(JdbcTemplate jdbc, MotorcycleService motorcycles, UserRepository users) {
        this.jdbc=jdbc; this.motorcycles=motorcycles; this.users=users;
    }
    public record Request(@NotBlank @Size(max=120) String title, @NotNull LocalDate dueDate, @NotNull @Min(0) @Max(2000000) Integer dueOdometerKm, @NotNull Boolean completed) {}
    private final RowMapper<Map<String,Object>> mapper = (rs,n) -> {
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id",rs.getString("id"));
        result.put("title",rs.getObject("title",String.class));
        result.put("dueDate",rs.getObject("due_date",LocalDate.class));
        result.put("dueOdometerKm",rs.getObject("due_odometer_km",Integer.class));
        result.put("completed",rs.getObject("completed",Boolean.class));
        return result;
    };
    // Cada consulta se restringe al propietario autenticado.
    private Map<String,Object> find(long owner, String id) {
        return jdbc.query("SELECT * FROM reminders WHERE motorcycle_id=? AND id=?",mapper,owner,id)
            .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @GetMapping public List<Map<String,Object>> list(Principal principal, @PathVariable long motorcycleId) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        return jdbc.query("SELECT * FROM reminders WHERE motorcycle_id=? ORDER BY id",mapper,owner);
    }
    @GetMapping("/{id}") public Map<String,Object> get(Principal principal, @PathVariable long motorcycleId, @PathVariable String id) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        return find(owner,id);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> create(Principal principal, @PathVariable long motorcycleId, @Valid @RequestBody Request body) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        String id=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO reminders (id,motorcycle_id,title,due_date,due_odometer_km,completed) VALUES (?,?,?,?,?,?)",id,owner,body.title(), body.dueDate(), body.dueOdometerKm(), body.completed());
        return find(owner,id);
    }
    @PutMapping("/{id}") public Map<String,Object> update(Principal principal, @PathVariable long motorcycleId, @PathVariable String id, @Valid @RequestBody Request body) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        if(jdbc.update("UPDATE reminders SET title=?,due_date=?,due_odometer_km=?,completed=? WHERE motorcycle_id=? AND id=?",body.title(), body.dueDate(), body.dueOdometerKm(), body.completed(),owner,id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return find(owner,id);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal, @PathVariable long motorcycleId, @PathVariable String id) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        if(jdbc.update("DELETE FROM reminders WHERE motorcycle_id=? AND id=?",owner,id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
