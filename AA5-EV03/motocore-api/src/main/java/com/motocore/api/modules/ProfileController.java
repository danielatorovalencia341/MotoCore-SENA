package com.motocore.api.modules;
import com.motocore.api.user.UserRepository;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
public class ProfileController {
    private final UserRepository users;
    public ProfileController(UserRepository users){this.users=users;}
    @GetMapping("/api/profile")
    public Map<String,Object> profile(Principal principal){
        var user=users.findByEmail(principal.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return Map.of("id",user.id(),"fullName",user.fullName(),"email",user.email());
    }
}
