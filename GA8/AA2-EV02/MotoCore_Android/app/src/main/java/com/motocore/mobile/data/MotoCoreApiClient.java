package com.motocore.mobile.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MotoCoreApiClient {
    private final String baseUrl;

    public MotoCoreApiClient(String baseUrl) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    public String register(String fullName, String email, String password) throws IOException {
        JSONObject body = new JSONObject();
        try {
            body.put("fullName", fullName);
            body.put("email", email);
            body.put("password", password);
        } catch (JSONException exception) {
            throw new IOException("No se pudo preparar la solicitud de registro.", exception);
        }
        return authRequest("/auth/register", body);
    }

    public String login(String email, String password) throws IOException {
        JSONObject body = new JSONObject();
        try {
            body.put("email", email);
            body.put("password", password);
        } catch (JSONException exception) {
            throw new IOException("No se pudo preparar la solicitud de inicio de sesión.", exception);
        }
        return authRequest("/auth/login", body);
    }

    public List<Motorcycle> listMotorcycles(String token) throws IOException {
        JSONArray response = getArray("/motorcycles", token);
        List<Motorcycle> motorcycles = new ArrayList<>();
        try {
            for (int index = 0; index < response.length(); index++) {
                JSONObject item = response.getJSONObject(index);
                motorcycles.add(new Motorcycle(
                        item.getLong("id"),
                        item.getString("brand"),
                        item.getString("model"),
                        item.getInt("modelYear"),
                        item.getString("plate"),
                        item.getInt("odometerKm")));
            }
        } catch (JSONException exception) {
            throw new IOException("La API devolvió una motocicleta con datos incompletos.", exception);
        }
        return motorcycles;
    }

    public void createMotorcycle(String token, String brand, String model, int year, String plate, int odometerKm)
            throws IOException {
        JSONObject body = new JSONObject();
        try {
            body.put("brand", brand);
            body.put("model", model);
            body.put("modelYear", year);
            body.put("plate", plate);
            body.put("odometerKm", odometerKm);
        } catch (JSONException exception) {
            throw new IOException("No se pudo preparar la motocicleta.", exception);
        }
        send("/motorcycles", token, "POST", body);
    }

    public List<MaintenanceRecord> listMaintenance(String token, long motorcycleId) throws IOException {
        JSONArray response = getArray("/motorcycles/" + motorcycleId + "/maintenance", token);
        List<MaintenanceRecord> records = new ArrayList<>();
        try {
            for (int index = 0; index < response.length(); index++) {
                JSONObject item = response.getJSONObject(index);
                records.add(new MaintenanceRecord(
                        item.getLong("id"),
                        item.getString("category"),
                        item.getString("description"),
                        item.getString("serviceDate"),
                        item.getInt("odometerKm"),
                        item.getDouble("cost")));
            }
        } catch (JSONException exception) {
            throw new IOException("La API devolvió un mantenimiento con datos incompletos.", exception);
        }
        return records;
    }

    public void createMaintenance(
            String token,
            long motorcycleId,
            String category,
            String description,
            String serviceDate,
            int odometerKm,
            double cost) throws IOException {
        JSONObject body = new JSONObject();
        try {
            body.put("category", category);
            body.put("description", description);
            body.put("serviceDate", serviceDate);
            body.put("odometerKm", odometerKm);
            body.put("cost", cost);
        } catch (JSONException exception) {
            throw new IOException("No se pudo preparar el mantenimiento.", exception);
        }
        send("/motorcycles/" + motorcycleId + "/maintenance", token, "POST", body);
    }

    public JSONArray listModule(String token, ModuleSpec module, long motorcycleId) throws IOException {
        return getArray(module.path(motorcycleId), token);
    }

    public void createModule(String token, ModuleSpec module, long motorcycleId, JSONObject body) throws IOException {
        send(module.path(motorcycleId), token, "POST", body);
    }

    public void updateModule(String token, ModuleSpec module, long motorcycleId, String id, JSONObject body) throws IOException {
        send(module.path(motorcycleId, id), token, "PUT", body);
    }

    public void deleteModule(String token, ModuleSpec module, long motorcycleId, String id) throws IOException {
        send(module.path(motorcycleId, id), token, "DELETE", null);
    }

    public JSONObject profile(String token) throws IOException {
        try {
            return new JSONObject(send("/profile", token, "GET", null));
        } catch (JSONException e) {
            throw new IOException("Perfil con formato inesperado.", e);
        }
    }

    private String authRequest(String path, JSONObject body) throws IOException {
        try {
            return new JSONObject(send(path, null, "POST", body)).getString("accessToken");
        } catch (JSONException exception) {
            throw new IOException("La respuesta de autenticación no contiene un token válido.", exception);
        }
    }

    private JSONArray getArray(String path, String token) throws IOException {
        try {
            return new JSONArray(send(path, token, "GET", null));
        } catch (JSONException exception) {
            throw new IOException("La respuesta de la API no tiene el formato esperado.", exception);
        }
    }

    private String send(String path, String token, String method, JSONObject body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(baseUrl + path).openConnection();
        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);
            connection.setRequestProperty("Accept", "application/json");
            if (token != null && !token.trim().isEmpty()) {
                connection.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();
            String response = stream == null ? "" : readBody(stream);
            if (status < 200 || status >= 300) {
                throw new IOException(errorMessage(status, response));
            }
            return response;
        } finally {
            connection.disconnect();
        }
    }

    private String readBody(InputStream stream) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
            return body.toString();
        }
    }

    private String errorMessage(int status, String response) {
        try {
            JSONObject problem = new JSONObject(response);
            String detail = problem.optString("detail");
            if (!detail.trim().isEmpty()) return detail;
            String message = problem.optString("message");
            if (!message.trim().isEmpty()) return message;
        } catch (JSONException ignored) {
            // Return the status message below when the server does not send JSON.
        }
        if (status == HttpURLConnection.HTTP_UNAUTHORIZED) {
            return "La sesión venció o las credenciales no son válidas. Inicia sesión de nuevo.";
        }
        return "La solicitud falló (HTTP " + status + ").";
    }
}
