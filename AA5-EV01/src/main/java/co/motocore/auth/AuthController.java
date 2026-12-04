package co.motocore.auth;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final Map<String, String> users = new ConcurrentHashMap<>();
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public record Credentials(String usuario, String contrasena) {}

    // Registra usuarios sin almacenar contraseñas en texto plano.
    @PostMapping("/registro")
    public ResponseEntity<Map<String,String>> register(@RequestBody Credentials credentials) {
        if (!valid(credentials)) return response(400, "Usuario o contraseña inválidos");
        String user = credentials.usuario().trim();
        if (users.putIfAbsent(user, encoder.encode(credentials.contrasena())) != null)
            return response(409, "El usuario ya existe");
        return response(201, "Registro satisfactorio");
    }

    // Comprueba las credenciales sin devolver información confidencial.
    @PostMapping("/login")
    public ResponseEntity<Map<String,String>> login(@RequestBody Credentials credentials) {
        if (!valid(credentials)) return response(400, "Usuario o contraseña inválidos");
        String hash = users.get(credentials.usuario().trim());
        if (hash == null || !encoder.matches(credentials.contrasena(), hash))
            return response(401, "Error en la autenticación");
        return response(200, "Autenticación satisfactoria");
    }

    private boolean valid(Credentials c) {
        return c != null && c.usuario() != null && !c.usuario().isBlank()
            && c.usuario().length() <= 100 && c.contrasena() != null
            && c.contrasena().length() >= 8
            && c.contrasena().getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72;
    }

    private ResponseEntity<Map<String,String>> response(int status, String message) {
        return ResponseEntity.status(status).body(Map.of("mensaje", message));
    }
}