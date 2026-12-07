package com.motocore.mobile.data;

import org.junit.Test;
import org.json.JSONObject;
import java.util.Map;
import static org.junit.Assert.*;

public class ModuleSpecTest {
    @Test public void gastosValidos() throws Exception {
        JSONObject p=ModuleSpec.EXPENSES.payload(Map.of("category","Combustible","description","Gasolina","expenseDate","2026-12-07","amount","32000.50"));
        assertEquals("Combustible",p.getString("category")); assertEquals(32000.50,p.getDouble("amount"),.001);
    }
    @Test public void gastoNegativoRechazado() {
        assertThrows(IllegalArgumentException.class,()->ModuleSpec.EXPENSES.payload(Map.of("category","Combustible","description","Gasolina","expenseDate","2026-12-07","amount","-1")));
    }
    @Test public void recorridoValido() throws Exception {
        JSONObject p=ModuleSpec.TRIPS.payload(Map.of("origin","Origen","destination","Destino","tripDate","2026-12-07","distanceKm","25.50","durationMinutes","60"));
        assertEquals(25.50,p.getDouble("distanceKm"),.001); assertEquals(60,p.getInt("durationMinutes"));
    }
    @Test public void recorridoSinDuracionRechazado() {
        assertThrows(IllegalArgumentException.class,()->ModuleSpec.TRIPS.payload(Map.of("origin","A","destination","B","tripDate","2026-12-07","distanceKm","25","durationMinutes","0")));
    }
    @Test public void recordatorioValido() throws Exception {
        JSONObject p=ModuleSpec.REMINDERS.payload(Map.of("title","Aceite","dueDate","2027-01-01","dueOdometerKm","15000","completed","false"));
        assertFalse(p.getBoolean("completed")); assertEquals(15000,p.getInt("dueOdometerKm"));
    }
    @Test public void recordatorioFechaInvalida() {
        assertThrows(IllegalArgumentException.class,()->ModuleSpec.REMINDERS.payload(Map.of("title","Aceite","dueDate","2026-02-30","dueOdometerKm","15000","completed","false")));
    }
    @Test public void proveedorValido() throws Exception {
        assertEquals("Taller",ModuleSpec.PROVIDERS.payload(Map.of("name","Taller","service","Mecánica","phone","123","address","Calle 1")).getString("name"));
    }
    @Test public void placaInvalida() {
        assertThrows(IllegalArgumentException.class,()->ModuleSpec.MOTORCYCLES.payload(Map.of("brand","Yamaha","model","FZ","modelYear","2026","plate","A","odometerKm","1")));
    }
    @Test public void kilometrajeNegativo() {
        assertThrows(IllegalArgumentException.class,()->ModuleSpec.MOTORCYCLES.payload(Map.of("brand","Yamaha","model","FZ","modelYear","2026","plate","ABC12D","odometerKm","-1")));
    }
    @Test public void costoNegativoRechazado() {
        assertThrows(IllegalArgumentException.class,()->ModuleSpec.MAINTENANCE.payload(Map.of("category","Aceite","description","Servicio","serviceDate","2026-12-07","odometerKm","12500","cost","-5")));
    }
    @Test public void rutasYAlcance() {
        assertEquals("/motorcycles/7/expenses",ModuleSpec.EXPENSES.path(7));
        assertEquals("/motorcycles/7/trips/abc-123",ModuleSpec.TRIPS.path(7,"abc-123"));
        assertEquals("/providers",ModuleSpec.PROVIDERS.path(0));
        assertEquals("/motorcycles",ModuleSpec.MOTORCYCLES.path(0));
        assertThrows(IllegalArgumentException.class,()->ModuleSpec.REMINDERS.path(0));
        assertThrows(IllegalArgumentException.class,()->ModuleSpec.EXPENSES.path(7,"../other"));
    }
}
