package com.motocore.mobile.data;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.RecordedRequest;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/** Pruebas del cliente real usando un servidor HTTP local controlado. */
public class MotoCoreApiClientTest {
    private MockWebServer server;
    private MotoCoreApiClient api;
    private RecordedRequest recorded;

    @Before public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        api = new MotoCoreApiClient(server.url("/api/").toString());
    }
    @After public void tearDown() throws IOException { if (server != null) server.shutdown(); }
    private void reply(int code, String json) {
        server.enqueue(new MockResponse().setResponseCode(code)
                .setHeader("Content-Type", "application/json").setBody(json));
    }
    private RecordedRequest request() throws InterruptedException {
        if (recorded == null) recorded = server.takeRequest(5, TimeUnit.SECONDS);
        assertNotNull("No se recibio la solicitud HTTP esperada", recorded);
        return recorded;
    }
    @Test public void registroDevuelveTokenYEnviaCampos() throws Exception {
        reply(201, "{\"accessToken\":\"token-prueba\"}");
        assertEquals("token-prueba", api.register("Usuario Prueba", "u@example.test", "ClavePrueba!"));
        assertEquals("POST", request().getMethod()); assertEquals("/api/auth/register", request().getPath());
        JSONObject j = new JSONObject(request().getBody().clone().readUtf8());
        assertEquals("Usuario Prueba", j.getString("fullName"));
        assertEquals("u@example.test", j.getString("email"));
        assertEquals("ClavePrueba!", j.getString("password")); assertNull(request().getHeader("Authorization"));
    }
    @Test public void inicioSesionDevuelveToken() throws Exception {
        reply(200, "{\"accessToken\":\"token-prueba\"}");
        assertEquals("token-prueba", api.login("u@example.test", "ClavePrueba!"));
        assertEquals("POST", request().getMethod()); assertEquals("/api/auth/login", request().getPath());
        assertEquals("u@example.test", new JSONObject(request().getBody().clone().readUtf8()).getString("email"));
    }
    @Test public void credencialesRechazadas() throws Exception {
        reply(401, "{}");
        IOException e = assertThrows(IOException.class, () -> api.login("u@example.test", "incorrecta"));
        assertTrue(e.getMessage().contains("credenciales"));
    }
    @Test public void autenticacionSinToken() throws Exception {
        reply(200, "{}");
        IOException e = assertThrows(IOException.class, () -> api.login("u@example.test", "clave"));
        assertTrue(e.getMessage().contains("token"));
    }
    @Test public void consultaMotocicletas() throws Exception {
        reply(200, "[{\"id\":7,\"brand\":\"YAMAHA\",\"model\":\"FZ\",\"modelYear\":2026,\"plate\":\"ABC12D\",\"odometerKm\":12500}]");
        List<Motorcycle> rows = api.listMotorcycles("token-prueba");
        assertEquals(1, rows.size()); assertEquals(7L, rows.get(0).id());
        assertEquals("YAMAHA", rows.get(0).brand()); assertEquals("FZ", rows.get(0).model());
        assertEquals(2026, rows.get(0).modelYear()); assertEquals("ABC12D", rows.get(0).plate());
        assertEquals(12500, rows.get(0).odometerKm()); assertEquals("GET", request().getMethod());
        assertEquals("/api/motorcycles", request().getPath()); assertEquals("Bearer token-prueba", request().getHeader("Authorization"));
    }
    @Test public void registroMotocicleta() throws Exception {
        reply(201, "{}"); api.createMotorcycle("token-prueba", "YAMAHA", "FZ", 2026, "ABC12D", 12500);
        assertEquals("POST", request().getMethod()); assertEquals("/api/motorcycles", request().getPath());
        assertEquals("Bearer token-prueba", request().getHeader("Authorization")); JSONObject j = new JSONObject(request().getBody().clone().readUtf8());
        assertEquals("YAMAHA", j.getString("brand")); assertEquals("FZ", j.getString("model"));
        assertEquals(2026, j.getInt("modelYear")); assertEquals("ABC12D", j.getString("plate"));
        assertEquals(12500, j.getInt("odometerKm"));
    }
    @Test public void consultaVacia() throws Exception {
        reply(200, "[]"); assertTrue(api.listMotorcycles("token-prueba").isEmpty());
    }
    @Test public void consultaMotocicletaIncompleta() throws Exception {
        reply(200, "[{\"id\":7}]");
        assertThrows(IOException.class, () -> api.listMotorcycles("token-prueba"));
    }
    @Test public void consultaMantenimiento() throws Exception {
        reply(200, "[{\"id\":9,\"category\":\"Aceite\",\"description\":\"Preventivo\",\"serviceDate\":\"2026-12-07\",\"odometerKm\":12500,\"cost\":65000}]");
        List<MaintenanceRecord> rows = api.listMaintenance("token-prueba", 7);
        assertEquals(1, rows.size()); MaintenanceRecord s = rows.get(0);
        assertEquals(9L, s.id()); assertEquals("Aceite", s.category());
        assertEquals("Preventivo", s.description()); assertEquals("2026-12-07", s.serviceDate());
        assertEquals(12500, s.odometerKm()); assertEquals(65000.0, s.cost(), 0.001);
        assertEquals("GET", request().getMethod()); assertEquals("/api/motorcycles/7/maintenance", request().getPath());
        assertEquals("Bearer token-prueba", request().getHeader("Authorization"));
    }
    @Test public void registroMantenimiento() throws Exception {
        reply(201, "{}"); api.createMaintenance("token-prueba", 7, "Aceite", "Preventivo", "2026-12-07", 12500, 65000);
        assertEquals("POST", request().getMethod()); assertEquals("/api/motorcycles/7/maintenance", request().getPath());
        assertEquals("Bearer token-prueba", request().getHeader("Authorization")); JSONObject j = new JSONObject(request().getBody().clone().readUtf8());
        assertEquals("Aceite", j.getString("category")); assertEquals("Preventivo", j.getString("description"));
        assertEquals("2026-12-07", j.getString("serviceDate")); assertEquals(12500, j.getInt("odometerKm"));
        assertEquals(65000.0, j.getDouble("cost"), 0.001);
    }
    @Test public void errorServidorConDetalle() throws Exception {
        reply(400, "{\"detail\":\"Datos incorrectos\"}");
        IOException e = assertThrows(IOException.class, () -> api.listMaintenance("token-prueba", 7));
        assertEquals("Datos incorrectos", e.getMessage());
    }
    @Test public void respuestaSinFormatoJson() throws Exception {
        reply(200, "no es JSON");
        assertThrows(IOException.class, () -> api.listMotorcycles("token-prueba"));
        assertEquals("GET", request().getMethod());
        assertEquals("/api/motorcycles", request().getPath());

        reply(200, "no es JSON");
        assertThrows(IOException.class, () -> api.listMaintenance("token-prueba", 7));
    }
}
