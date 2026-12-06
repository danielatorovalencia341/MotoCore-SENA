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
@RequestMapping("/api/motorcycles/{motorcycleId}/expenses")
public class ExpenseController {
    private final JdbcTemplate jdbc;
    private final MotorcycleService motorcycles;
    private final UserRepository users;
    public ExpenseController(JdbcTemplate jdbc, MotorcycleService motorcycles, UserRepository users) {
        this.jdbc=jdbc; this.motorcycles=motorcycles; this.users=users;
    }
    public record Request(@NotBlank @Size(max=60) String category, @NotBlank @Size(max=250) String description, @NotNull LocalDate expenseDate, @NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) BigDecimal amount) {}
    private final RowMapper<Map<String,Object>> mapper = (rs,n) -> {
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id",rs.getString("id"));
        result.put("category",rs.getObject("category",String.class));
        result.put("description",rs.getObject("description",String.class));
        result.put("expenseDate",rs.getObject("expense_date",LocalDate.class));
        result.put("amount",rs.getObject("amount",BigDecimal.class));
        return result;
    };
    // Cada consulta se restringe al propietario autenticado.
    private Map<String,Object> find(long owner, String id) {
        return jdbc.query("SELECT * FROM expenses WHERE motorcycle_id=? AND id=?",mapper,owner,id)
            .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @GetMapping public List<Map<String,Object>> list(Principal principal, @PathVariable long motorcycleId) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        return jdbc.query("SELECT * FROM expenses WHERE motorcycle_id=? ORDER BY id",mapper,owner);
    }
    @GetMapping("/{id}") public Map<String,Object> get(Principal principal, @PathVariable long motorcycleId, @PathVariable String id) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        return find(owner,id);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> create(Principal principal, @PathVariable long motorcycleId, @Valid @RequestBody Request body) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        String id=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO expenses (id,motorcycle_id,category,description,expense_date,amount) VALUES (?,?,?,?,?,?)",id,owner,body.category(), body.description(), body.expenseDate(), body.amount());
        return find(owner,id);
    }
    @PutMapping("/{id}") public Map<String,Object> update(Principal principal, @PathVariable long motorcycleId, @PathVariable String id, @Valid @RequestBody Request body) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        if(jdbc.update("UPDATE expenses SET category=?,description=?,expense_date=?,amount=? WHERE motorcycle_id=? AND id=?",body.category(), body.description(), body.expenseDate(), body.amount(),owner,id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return find(owner,id);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal, @PathVariable long motorcycleId, @PathVariable String id) {
        long owner = motorcycles.findOne(principal.getName(), motorcycleId).id();
        if(jdbc.update("DELETE FROM expenses WHERE motorcycle_id=? AND id=?",owner,id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
