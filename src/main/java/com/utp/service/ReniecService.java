package com.utp.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.utp.dto.ReniecResultadoDTO;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

// Servicio REST cliente de Decolecta RENIEC: consulta datos por DNI usando java.net.http.HttpClient y Gson
public class ReniecService {

    private static final String ENDPOINT_BASE = "https://api.decolecta.com/v1/reniec/dni?numero=";
    private static final Duration TIMEOUT_CONEXION = Duration.ofSeconds(6);
    private static final Duration TIMEOUT_RESPUESTA = Duration.ofSeconds(8);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT_CONEXION)
            .build();

    public ReniecResultadoDTO consultarPorDni(String dni) {
        String dniLimpio = dni != null ? dni.trim() : "";

        // 1. Validar formato peruano de DNI (exactamente 8 dígitos numéricos)
        if (!dniLimpio.matches("\\d{8}")) {
            return ReniecResultadoDTO.error("api.reniec.dni_invalido", null);
        }

        // 2. Leer el token desde config.properties (fuera del código fuente)
        String token = ConfigApiUtil.obtenerTokenDecolecta();
        if (token == null) {
            return ReniecResultadoDTO.aviso("api.reniec.token_faltante", null);
        }

        // 3. Ejecutar petición HTTP GET con autorización Bearer y timeout controlado
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT_BASE + dniLimpio))
                    .timeout(TIMEOUT_RESPUESTA)
                    .header("Accept", "application/json")
                    .header("Authorization", "Bearer " + token)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return interpretarRespuesta(dniLimpio, response.statusCode(), response.body());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ReniecResultadoDTO.error("api.reniec.sin_conexion", null);
        } catch (IOException e) {
            return ReniecResultadoDTO.error("api.reniec.sin_conexion", null);
        }
    }

    private ReniecResultadoDTO interpretarRespuesta(String dni, int status, String body) {
        if (status == 401 || status == 403) {
            return ReniecResultadoDTO.error("api.reniec.token_invalido", status);
        }
        if (status == 404 || status == 422) {
            return ReniecResultadoDTO.aviso("api.reniec.no_encontrado", dni);
        }
        if (status == 429) {
            return ReniecResultadoDTO.aviso("api.reniec.limite", null);
        }
        if (status != 200 || body == null || body.isBlank()) {
            return ReniecResultadoDTO.error("api.reniec.error_respuesta", status);
        }

        try {
            JsonElement raiz = JsonParser.parseString(body);
            if (!raiz.isJsonObject()) {
                return ReniecResultadoDTO.error("api.reniec.error_respuesta", status);
            }
            JsonObject obj = raiz.getAsJsonObject();
            // Si la respuesta viene envuelta en {"data": {...}}, desempaquetarla
            if (obj.has("data") && obj.get("data").isJsonObject()) {
                obj = obj.getAsJsonObject("data");
            }

            // Soporta tanto el esquema Decolecta v1 (first_name/first_last_name/second_last_name)
            // como el esquema clásico en español (nombres/apellidoPaterno/apellidoMaterno)
            String nombres = primerTexto(obj, "first_name", "nombres", "preNombres");
            String apePat = primerTexto(obj, "first_last_name", "apellidoPaterno", "apellido_paterno", "apePaterno");
            String apeMat = primerTexto(obj, "second_last_name", "apellidoMaterno", "apellido_materno", "apeMaterno");

            String apellidos = (apePat + " " + apeMat).trim();
            if (nombres.isEmpty() && apellidos.isEmpty()) {
                return ReniecResultadoDTO.aviso("api.reniec.no_encontrado", dni);
            }

            return ReniecResultadoDTO.ok(dni, nombres, apellidos);
        } catch (JsonSyntaxException e) {
            return ReniecResultadoDTO.error("api.reniec.error_respuesta", status);
        }
    }

    private String primerTexto(JsonObject obj, String... claves) {
        for (String clave : claves) {
            if (obj.has(clave) && !obj.get(clave).isJsonNull()) {
                String valor = obj.get(clave).getAsString().trim();
                if (!valor.isEmpty()) {
                    return valor;
                }
            }
        }
        return "";
    }
}
