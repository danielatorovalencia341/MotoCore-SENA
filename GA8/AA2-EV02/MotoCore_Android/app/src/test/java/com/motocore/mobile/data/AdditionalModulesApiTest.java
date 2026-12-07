package com.motocore.mobile.data;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class AdditionalModulesApiTest {
    @Test public void operacionesCrudPorModulo() throws Exception {
        try(MockWebServer server=new MockWebServer()) {
            server.start();
            MotoCoreApiClient api=new MotoCoreApiClient(server.url("/api").toString());
            for(ModuleSpec spec:ModuleSpec.values()) {
                String path="/api"+spec.path(7);
                JSONObject body=new JSONObject();
                body.put("sample","fixture");
                // La validación del cuerpo real se verifica en ModuleSpecTest.
                server.enqueue(new MockResponse().setBody("[]"));
                assertEquals(0,api.listModule("test-token",spec,7).length());
                verify(server,"GET",path);
                server.enqueue(new MockResponse().setResponseCode(201).setBody("{}"));
                api.createModule("test-token",spec,7,body);
                assertEquals("fixture",new JSONObject(verify(server,"POST",path).getBody().readUtf8()).getString("sample"));
                server.enqueue(new MockResponse().setBody("{}"));
                api.updateModule("test-token",spec,7,"123",body);
                verify(server,"PUT",path+"/123");
                server.enqueue(new MockResponse().setResponseCode(204));
                api.deleteModule("test-token",spec,7,"123");
                verify(server,"DELETE",path+"/123");
            }
        }
    }
    @Test public void perfilAutenticado() throws Exception {
        try(MockWebServer server=new MockWebServer()) {
            server.start(); MotoCoreApiClient api=new MotoCoreApiClient(server.url("/api").toString());
            server.enqueue(new MockResponse().setBody("{\"id\":1,\"fullName\":\"Usuario de prueba\",\"email\":\"u@example.test\"}"));
            assertEquals("Usuario de prueba",api.profile("test-token").getString("fullName"));
            verify(server,"GET","/api/profile");
        }
    }
    private RecordedRequest verify(MockWebServer server,String method,String path) throws Exception {
        RecordedRequest r=server.takeRequest(3,TimeUnit.SECONDS);
        assertNotNull(r); assertEquals(method,r.getMethod()); assertEquals(path,r.getPath());
        assertEquals("Bearer test-token",r.getHeader("Authorization"));return r;
    }
}
