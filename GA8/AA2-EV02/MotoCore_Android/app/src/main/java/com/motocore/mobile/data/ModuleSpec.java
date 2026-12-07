package com.motocore.mobile.data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/** Contratos de los módulos según los controladores de la API Spring Boot. */
public enum ModuleSpec {
    MOTORCYCLES("Gestionar motocicletas", "motorcycles", false,
        field("brand","Marca","text",80), field("model","Modelo","text",80),
        field("modelYear","Año","year",4), field("plate","Placa","plate",12),
        field("odometerKm","Kilometraje","odometer",7)),
    MAINTENANCE("Gestionar mantenimientos","maintenance",true,
        field("category","Tipo","text",60), field("description","Descripción","text",500),
        field("serviceDate","Fecha (AAAA-MM-DD)","date",10),
        field("odometerKm","Kilometraje","odometer",7), field("cost","Costo (COP)","cost",16)),
    EXPENSES("Gastos y combustible","expenses",true,
        field("category","Categoría (p. ej. Combustible)","text",60),
        field("description","Descripción","text",250),
        field("expenseDate","Fecha (AAAA-MM-DD)","date",10), field("amount","Valor (COP)","amount",16)),
    TRIPS("Recorridos","trips",true,
        field("origin","Origen","text",120), field("destination","Destino","text",120),
        field("tripDate","Fecha (AAAA-MM-DD)","date",10), field("distanceKm","Distancia (km)","distance",12),
        field("durationMinutes","Duración (minutos)","duration",10)),
    REMINDERS("Recordatorios","reminders",true,
        field("title","Título","text",120), field("dueDate","Fecha límite (AAAA-MM-DD)","date",10),
        field("dueOdometerKm","Kilometraje límite","odometer",7), field("completed","Completado","boolean",5)),
    PROVIDERS("Proveedores","providers",false,
        field("name","Nombre","text",120), field("service","Servicio","text",120),
        field("phone","Teléfono","text",30), field("address","Dirección","text",250));

    public final String title;
    private final String resource;
    public final boolean motorcycleScoped;
    public final Field[] fields;

    ModuleSpec(String title,String resource,boolean motorcycleScoped,Field... fields) {
        this.title=title; this.resource=resource; this.motorcycleScoped=motorcycleScoped; this.fields=fields;
    }
    public String path(long motorcycleId) {
        if(motorcycleScoped && motorcycleId<=0) throw new IllegalArgumentException("Selecciona una motocicleta.");
        return motorcycleScoped?"/motorcycles/"+motorcycleId+"/"+resource:"/"+resource;
    }
    public String path(long motorcycleId,String id) {
        if(id==null || !id.matches("[A-Za-z0-9-]+")) throw new IllegalArgumentException("Identificador inválido.");
        return path(motorcycleId)+"/"+id;
    }
    public JSONObject payload(Map<String,String> values) {
        JSONObject body=new JSONObject();
        for(Field f: fields) {
            String s=values.get(f.key);
            if(s==null || s.trim().isEmpty()) throw new IllegalArgumentException("Completa: "+f.label);
            s=s.trim();
            if(s.length()>f.maxLength) throw new IllegalArgumentException("Valor demasiado largo: "+f.label);
            try {
                Object v;
                switch(f.type) {
                    case "text": v=s; break;
                    case "plate":
                        if(!s.matches("[A-Za-z0-9-]{4,12}")) throw new IllegalArgumentException();
                        v=s.toUpperCase(java.util.Locale.ROOT); break;
                    case "date": v=LocalDate.parse(s).toString(); break;
                    case "year": v=boundedInt(s,1950,2100); break;
                    case "odometer": v=boundedInt(s,0,2000000); break;
                    case "duration": v=boundedInt(s,1,Integer.MAX_VALUE); break;
                    case "cost": v=decimal(s,10,false); break;
                    case "amount": v=decimal(s,10,true); break;
                    case "distance": v=decimal(s,8,true); break;
                    case "boolean":
                        if(!s.equals("true")&&!s.equals("false")) throw new IllegalArgumentException();
                        v=Boolean.valueOf(s); break;
                    default: throw new IllegalArgumentException();
                }
                body.put(f.key,v);
            } catch(RuntimeException|JSONException ex) {
                throw new IllegalArgumentException("Revisa el campo: "+f.label,ex);
            }
        }
        return body;
    }
    private static int boundedInt(String s,int min,int max) {
        int v=Integer.parseInt(s);
        if(v<min||v>max) throw new IllegalArgumentException();
        return v;
    }
    private static BigDecimal decimal(String s,int digits,boolean positive) {
        BigDecimal v=new BigDecimal(s);
        if(v.scale()>2 || v.scale()<0 || v.precision()-v.scale()>digits ||
                v.signum()<0 || (positive && v.signum()==0)) throw new IllegalArgumentException();
        return v;
    }
    private static Field field(String key,String label,String type,int maxLength) {
        return new Field(key,label,type,maxLength);
    }
    public static final class Field {
        public final String key,label,type;
        public final int maxLength;
        Field(String key,String label,String type,int maxLength) {
            this.key=key; this.label=label; this.type=type; this.maxLength=maxLength;
        }
    }
}
