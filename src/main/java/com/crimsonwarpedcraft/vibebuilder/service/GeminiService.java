package com.crimsonwarpedcraft.vibebuilder.service;

import com.crimsonwarpedcraft.vibebuilder.config.ConfigManager;
import com.crimsonwarpedcraft.vibebuilder.model.GeneratedBlock;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class GeminiService {
    private final ConfigManager configManager;
    private final HttpClient client;
    private final Gson gson;

    public GeminiService(ConfigManager configManager) {
        this.configManager = configManager;
        this.client = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    public CompletableFuture<List<GeneratedBlock>> generateStructure(String prompt) {
        String apiKey = configManager.getGeminiApiKey();
        String model = configManager.getGeminiModel();
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey;

        JsonObject requestBody = new JsonObject();
        
        // System Instruction
        JsonObject systemInstruction = new JsonObject();
        JsonArray systemParts = new JsonArray();
        JsonObject systemPart = new JsonObject();
        systemPart.addProperty("text", configManager.getSystemInstructions());
        systemParts.add(systemPart);
        systemInstruction.add("parts", systemParts);
        requestBody.add("systemInstruction", systemInstruction);

        // Contents
        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        parts.add(part);
        content.add("parts", parts);
        contents.add(content);
        requestBody.add("contents", contents);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(requestBody)))
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new RuntimeException("Gemini API Error: " + response.body());
                    }
                    return parseResponse(response.body());
                });
    }

    private List<GeneratedBlock> parseResponse(String jsonResponse) {
        JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();
        JsonArray candidates = root.getAsJsonArray("candidates");
        if (candidates == null || candidates.size() == 0) return List.of();

        String text = candidates.get(0).getAsJsonObject()
                .getAsJsonObject("content")
                .getAsJsonArray("parts").get(0).getAsJsonObject()
                .get("text").getAsString();

        // Clean markdown if present
        text = text.replace("```json", "").replace("```", "").trim();

        return gson.fromJson(text, new TypeToken<List<GeneratedBlock>>(){}.getType());
    }
}

