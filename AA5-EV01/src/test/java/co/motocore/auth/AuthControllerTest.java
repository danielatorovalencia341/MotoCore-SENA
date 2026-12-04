package co.motocore.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void registrationAndLogin() throws Exception {
        String credentials = "{\"usuario\":\"motero_demo\",\"contrasena\":\"MotoDemo2026\"}";
        mvc.perform(post("/api/auth/registro").contentType("application/json").content(credentials))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.mensaje").value("Registro satisfactorio"));
        mvc.perform(post("/api/auth/login").contentType("application/json").content(credentials))
            .andExpect(status().isOk()).andExpect(jsonPath("$.mensaje").value("Autenticación satisfactoria"));
        mvc.perform(post("/api/auth/registro").contentType("application/json").content(credentials))
            .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/login").contentType("application/json")
            .content("{\"usuario\":\"motero_demo\",\"contrasena\":\"Incorrecta2026\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidAndUnknownUsers() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType("application/json")
            .content("{\"usuario\":\"\",\"contrasena\":\"123\"}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/login").contentType("application/json")
            .content("{\"usuario\":\"desconocido\",\"contrasena\":\"MotoDemo2026\"}")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType("application/json").content("{")).andExpect(status().isBadRequest());
    }
}