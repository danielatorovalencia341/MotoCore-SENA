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
@RequestMapping("/api/providers")
public class ProviderController {
    private final JdbcTemplate jdbc;
    private final MotorcycleService motorcycles;
    private final UserRepository users;
    public ProviderController(JdbcTemplate jdbc, MotorcycleService motorcycles, UserRepository users) {
        this.jdbc=jdbc; this.motorcycles=motorcycles; this.users=users;
    }
    public record Request(@NotBlank @Size(max=120) String name, @NotBlank @Size(max=120) String service, @NotBlank @Size(max=30) String phone, @NotBlank @Size(max=250) String address) {}
    private final RowMapper<Map<String,Object>> mapper = (rs,n) -> {
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id",rs.getString("id"));
        result.put("name",rs.getObject("name",String.class));
        result.put("service",rs.getObject("service",String.class));
        result.put("phone",rs.getObject("phone",String.class));
        result.put("address",rs.getObject("address",String.class));
        return result;
    };
    // Cada consulta se restringe al propietario autenticado.
    private Map<String,Object> find(String owner, String id) {
        return jdbc.query("SELECT * FROM providers WHERE user_id=? AND id=?",mapper,owner,id)
            .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @GetMapping public List<Map<String,Object>> list(Principal principal) {
        String owner = users.findByEmail(principal.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).id().toString();
        return jdbc.query("SELECT * FROM providers WHERE user_id=? ORDER BY id",mapper,owner);
    }
    @GetMapping("/{id}") public Map<String,Object> get(Principal principal, @PathVariable String id) {
        String owner = users.findByEmail(principal.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).id().toString();
        return find(owner,id);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> create(Principal principal, @Valid @RequestBody Request body) {
        String owner = users.findByEmail(principal.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).id().toString();
        String id=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO providers (id,user_id,name,service,phone,address) VALUES (?,?,?,?,?,?)",id,owner,body.name(), body.service(), body.phone(), body.address());
        return find(owner,id);
    }
    @PutMapping("/{id}") public Map<String,Object> update(Principal principal, @PathVariable String id, @Valid @RequestBody Request body) {
        String owner = users.findByEmail(principal.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).id().toString();
        if(jdbc.update("UPDATE providers SET name=?,service=?,phone=?,address=? WHERE user_id=? AND id=?",body.name(), body.service(), body.phone(), body.address(),owner,id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return find(owner,id);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal, @PathVariable String id) {
        String owner = users.findByEmail(principal.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).id().toString();
        if(jdbc.update("DELETE FROM providers WHERE user_id=? AND id=?",owner,id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
