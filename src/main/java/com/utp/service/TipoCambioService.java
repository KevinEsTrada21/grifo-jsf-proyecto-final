package com.utp.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.utp.dto.TipoCambioDTO;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

// Servicio REST complementario: consulta el Tipo de Cambio SUNAT del día en Decolecta
public class TipoCambioService {

    private static final String ENDPOINT = "https://api.decolecta.com/v1/tipo-cambio/sunat";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public TipoCambioDTO consultarTipoCambioHoy() {
        String token = ConfigApiUtil.obtenerTokenDecolecta();
        if (token == null) {
            return TipoCambioDTO.noDisponible();
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT))
                    .timeout(Duration.ofSeconds(6))
                    .header("Accept", "application/json")
                    .header("Authorization", "Bearer " + token)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200 || response.body() == null || response.body().isBlank()) {
                return TipoCambioDTO.noDisponible();
            }

            JsonElement raiz = JsonParser.parseString(response.body());
            if (!raiz.isJsonObject()) {
                return TipoCambioDTO.noDisponible();
            }
            JsonObject obj = raiz.getAsJsonObject();
            String compra = leerCampo(obj, "buy_price", "precioCompra", "compra");
            String venta = leerCampo(obj, "sell_price", "precioVenta", "venta");
            String fecha = leerCampo(obj, "date", "fecha");
            if (compra.isEmpty() || venta.isEmpty()) {
                return TipoCambioDTO.noDisponible();
            }
            return TipoCambioDTO.ok(compra, venta, fecha);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return TipoCambioDTO.noDisponible();
        } catch (IOException | JsonSyntaxException e) {
            return TipoCambioDTO.noDisponible();
        }
    }

    private String leerCampo(JsonObject obj, String... claves) {
        for (String clave : claves) {
            if (obj.has(clave) && !obj.get(clave).isJsonNull()) {
                String v = obj.get(clave).getAsString().trim();
                if (!v.isEmpty()) {
                    return v;
                }
            }
        }
        return "";
    }
}
