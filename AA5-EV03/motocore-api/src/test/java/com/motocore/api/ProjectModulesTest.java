package com.motocore.api;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class ProjectModulesTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    String register(String email)throws Exception {
        var r=mvc.perform(post("/api/auth/register").contentType("application/json").content(json.writeValueAsString(java.util.Map.of("fullName","Test Rider","email",email,"password","MotoDemo2026")))).andExpect(status().isCreated()).andReturn();
        return "Bearer "+json.readTree(r.getResponse().getContentAsString()).get("accessToken").asText();
    }
    void crud(String path,String token,String other,String body)throws Exception{
        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        mvc.perform(post(path).header("Authorization",token).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
        var r=mvc.perform(post(path).header("Authorization",token).contentType("application/json").content(body)).andExpect(status().isCreated()).andReturn();
        String id=json.readTree(r.getResponse().getContentAsString()).get("id").asText();
        mvc.perform(get(path).header("Authorization",token)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(path+"/"+id).header("Authorization",token)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(get(path+"/"+id).header("Authorization",other)).andExpect(status().isNotFound());
        mvc.perform(put(path+"/"+id).header("Authorization",token).contentType("application/json").content(body)).andExpect(status().isOk());
        mvc.perform(delete(path+"/"+id).header("Authorization",other)).andExpect(status().isNotFound());
        mvc.perform(delete(path+"/"+id).header("Authorization",token)).andExpect(status().isNoContent());
        mvc.perform(get(path+"/"+id).header("Authorization",token)).andExpect(status().isNotFound());
    }
    @Test void projectServices()throws Exception{
        String token=register("project-owner@example.test"),other=register("project-other@example.test");
        mvc.perform(get("/api/profile").header("Authorization",token)).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("project-owner@example.test")).andExpect(jsonPath("$.passwordHash").doesNotExist());
        var moto=mvc.perform(post("/api/motorcycles").header("Authorization",token).contentType("application/json").content("{\"brand\":\"Yamaha\",\"model\":\"FZ\",\"modelYear\":2022,\"plate\":\"PRO789\",\"odometerKm\":12000}")).andExpect(status().isCreated()).andReturn();
        long id=json.readTree(moto.getResponse().getContentAsString()).get("id").asLong();
        crud("/api/motorcycles/"+id+"/expenses", token, other, "{\"category\":\"Combustible\",\"description\":\"Tanqueada\",\"expenseDate\":\"2026-12-05\",\"amount\":45000}");
        crud("/api/motorcycles/"+id+"/trips", token, other, "{\"origin\":\"Santa Rosa de Cabal\",\"destination\":\"Pereira\",\"tripDate\":\"2026-12-05\",\"distanceKm\":20,\"durationMinutes\":40}");
        crud("/api/motorcycles/"+id+"/reminders", token, other, "{\"title\":\"Cambio de aceite\",\"dueDate\":\"2027-01-05\",\"dueOdometerKm\":15000,\"completed\":false}");
        crud("/api/providers", token, other, "{\"name\":\"Taller de prueba\",\"service\":\"Mantenimiento\",\"phone\":\"3000000000\",\"address\":\"Dirección de ejemplo\"}");
    }
}
