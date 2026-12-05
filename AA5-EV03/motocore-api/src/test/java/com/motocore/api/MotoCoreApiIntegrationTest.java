package com.motocore.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MotoCoreApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    String register(String email) throws Exception {
        var response = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(java.util.Map.of("fullName","Test Rider","email",email,"password","safe-pass-123"))))
            .andExpect(status().isCreated()).andReturn();
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(java.util.Map.of("email",email,"password","safe-pass-123"))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.tokenType").value("Bearer"));
        return "Bearer " + mapper.readTree(response.getResponse().getContentAsString()).get("accessToken").asText();
    }

    long motorcycle(String token, String plate) throws Exception {
        var result = mvc.perform(post("/api/motorcycles").header("Authorization",token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"brand\":\"Yamaha\",\"model\":\"FZ\",\"modelYear\":2022,\"plate\":\""+plate+"\",\"odometerKm\":12000}"))
            .andExpect(status().isCreated()).andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test void motorcycleCrud() throws Exception {
        String owner=register("owner@example.test"), other=register("other@example.test");
        long id=motorcycle(owner,"ABC123");
        mvc.perform(get("/api/motorcycles").header("Authorization",owner)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/motorcycles/{id}",id).header("Authorization",other)).andExpect(status().isNotFound());
        mvc.perform(put("/api/motorcycles/{id}",id).header("Authorization",owner).contentType(MediaType.APPLICATION_JSON)
            .content("{\"brand\":\"Yamaha\",\"model\":\"FZ-S\",\"modelYear\":2022,\"plate\":\"ABC123\",\"odometerKm\":13000}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.model").value("FZ-S"));
        mvc.perform(delete("/api/motorcycles/{id}",id).header("Authorization",owner)).andExpect(status().isNoContent());
    }

    @Test void maintenanceCrud() throws Exception {
        String owner=register("rider@example.test"), other=register("visitor@example.test");
        long id=motorcycle(owner,"XYZ456");
        String path="/api/motorcycles/"+id+"/maintenance";
        String body="{\"category\":\"Aceite\",\"description\":\"Cambio preventivo\",\"serviceDate\":\"2026-01-15\",\"odometerKm\":18000,\"cost\":85000.00}";
        mvc.perform(get(path).header("Authorization",other)).andExpect(status().isNotFound());
        var result=mvc.perform(post(path).header("Authorization",owner).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn();
        long mid=mapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(put(path+"/"+mid).header("Authorization",owner).contentType(MediaType.APPLICATION_JSON).content(body.replace("Aceite","Aceite y filtro"))).andExpect(status().isOk());
        mvc.perform(get(path).header("Authorization",owner)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(delete(path+"/"+mid).header("Authorization",owner)).andExpect(status().isNoContent());
    }

    @Test void rejectsInvalidRequests() throws Exception {
        mvc.perform(get("/api/motorcycles")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/motorcycles").header("Authorization","Bearer invalid")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":\"Test User\",\"email\":\"invalid\",\"password\":\"123\"}")).andExpect(status().isBadRequest());
    }

    @Test void cors() throws Exception {
        mvc.perform(options("/api/auth/login").header("Origin","http://127.0.0.1:5173").header("Access-Control-Request-Method","POST").header("Access-Control-Request-Headers","content-type"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin","http://127.0.0.1:5173"));
    }
}
