/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.mantenimiento.mesa_soporte.services.GroqService
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.stereotype.Service
 *  org.springframework.web.reactive.function.client.WebClient
 *  org.springframework.web.reactive.function.client.WebClient$RequestBodySpec
 */
package com.mantenimiento.mesa_soporte.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GroqService {
    @Value(value="${groq.api.key}")
    private String apiKey;
    @Value(value="${groq.api.url}")
    private String apiUrl;
    @Value(value="${groq.model}")
    private String model;
    private final WebClient webClient;
    private final Gson gson;

    public GroqService(@Value(value="${groq.api.key}") String apiKey, @Value(value="${groq.api.url}") String apiUrl, @Value(value="${groq.model}") String model) {
        this.model = model;
        this.webClient = WebClient.builder().baseUrl(apiUrl.replace("/chat/completions", "")).defaultHeader("Authorization", new String[]{"Bearer " + apiKey}).defaultHeader("Content-Type", new String[]{"application/json"}).build();
        this.gson = new Gson();
    }

    public String enviarMensaje(String prompt) {
        try {
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", this.model);
            requestBody.addProperty("temperature", (Number)0.3);
            requestBody.addProperty("max_tokens", (Number)256);
            JsonArray messages = new JsonArray();
            JsonObject systemMessage = new JsonObject();
            systemMessage.addProperty("role", "system");
            systemMessage.addProperty("content", "Eres un asistente de soporte t\u00e9cnico experto y conciso.");
            messages.add((JsonElement)systemMessage);
            JsonObject userMessage = new JsonObject();
            userMessage.addProperty("role", "user");
            userMessage.addProperty("content", prompt);
            messages.add((JsonElement)userMessage);
            requestBody.add("messages", (JsonElement)messages);
            System.out.println("\ud83e\udd16 Enviando a Groq: " + requestBody.toString());
            String response = (String)((WebClient.RequestBodySpec)((WebClient.RequestBodySpec)((WebClient.RequestBodySpec)this.webClient.post().uri(this.apiUrl, new Object[0])).header("Authorization", new String[]{"Bearer " + this.apiKey})).header("Content-Type", new String[]{"application/json"})).bodyValue((Object)requestBody.toString()).retrieve().onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), clientResponse -> clientResponse.bodyToMono(String.class).map(body -> {
                System.err.println("\u274c Error Groq API (" + String.valueOf(clientResponse.statusCode()) + "): " + body);
                return new RuntimeException("Groq API error: " + body);
            })).bodyToMono(String.class).block();
            System.out.println("\ud83d\udce5 Respuesta de Groq: " + response);
            JsonObject jsonResponse = (JsonObject)this.gson.fromJson(response, JsonObject.class);
            JsonArray choices = jsonResponse.getAsJsonArray("choices");
            if (choices != null && choices.size() > 0) {
                JsonObject firstChoice = choices.get(0).getAsJsonObject();
                JsonObject message = firstChoice.getAsJsonObject("message");
                String content = message.get("content").getAsString();
                System.out.println("\u2705 Contenido extra\u00eddo: " + content);
                return content;
            }
            return "Error al procesar respuesta";
        }
        catch (Exception e) {
            System.err.println("\u274c Error al llamar a Groq API: " + e.getMessage());
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }

    public String clasificarTicket(String titulo, String descripcion) {
        String prompt = this.construirPromptClasificacion(titulo, descripcion);
        String respuesta = this.enviarMensaje(prompt);
        return this.extraerCategoria(respuesta);
    }

    public String generarRespuestaAutomatica(String titulo, String descripcion, String categoria) {
        String prompt = this.construirPromptRespuesta(titulo, descripcion, categoria);
        return this.enviarMensaje(prompt);
    }

    private String construirPromptClasificacion(String titulo, String descripcion) {
        return String.format("Clasifica el siguiente ticket de soporte t\u00e9cnico en UNA de estas categor\u00edas:\n\nCASO_1: Problemas simples (FAQ). Ejemplos: olvid\u00e9 contrase\u00f1a, c\u00f3mo actualizar, configuraci\u00f3n b\u00e1sica, internet lento.\n\nCASO_2: Problemas de software (soporte remoto). Ejemplos: errores de Windows, programas no abren, virus, pantalla azul.\n\nCASO_3: Problemas de hardware (revisi\u00f3n f\u00edsica). Ejemplos: no enciende, pantalla rota, ruidos, sobrecalentamiento, bater\u00eda.\n\nTICKET:\nT\u00edtulo: %s\nDescripci\u00f3n: %s\n\nResponde SOLO con: CASO_1, CASO_2 o CASO_3 (sin explicaci\u00f3n adicional)\n", titulo, descripcion);
    }

    private String construirPromptRespuesta(String titulo, String descripcion, String categoria) {
        String contextoCategoria = switch (categoria) {
            case "CASO_1" -> "Este problema se puede resolver con informaci\u00f3n de nuestras preguntas frecuentes.";
            case "CASO_2" -> "Este problema requiere soporte remoto. Nos conectaremos a tu equipo usando AnyDesk.";
            case "CASO_3" -> "Este problema requiere revisi\u00f3n f\u00edsica. Deber\u00e1s traer tu computadora a nuestras instalaciones.";
            default -> "";
        };
        return String.format("Un usuario report\u00f3 este problema:\n\nT\u00edtulo: %s\nDescripci\u00f3n: %s\n\n%s\n\nGenera una respuesta profesional y amigable (m\u00e1ximo 100 palabras):\n- Confirma que entendiste el problema\n- Indica el tipo de soporte que recibir\u00e1\n- Da UN paso inicial que puede intentar\n- S\u00e9 emp\u00e1tico y tranquilizador\n", titulo, descripcion, contextoCategoria);
    }

    private String extraerCategoria(String respuesta) {
        respuesta = respuesta.toUpperCase().trim();
        System.out.println("\ud83d\udd0d Analizando respuesta: " + respuesta);
        if (respuesta.contains("CASO_1") || respuesta.contains("CASO 1")) {
            return "CASO_1";
        }
        if (respuesta.contains("CASO_3") || respuesta.contains("CASO 3")) {
            return "CASO_3";
        }
        if (respuesta.contains("CASO_2") || respuesta.contains("CASO 2")) {
            return "CASO_2";
        }
        if (respuesta.contains("FAQ") || respuesta.contains("SIMPLE") || respuesta.contains("B\u00c1SIC")) {
            return "CASO_1";
        }
        if (respuesta.contains("HARDWARE") || respuesta.contains("F\u00cdSIC")) {
            return "CASO_3";
        }
        if (respuesta.contains("SOFTWARE") || respuesta.contains("REMOT")) {
            return "CASO_2";
        }
        System.out.println("\u26a0\ufe0f No se pudo clasificar, usando CASO_2 por defecto");
        return "CASO_2";
    }
}

