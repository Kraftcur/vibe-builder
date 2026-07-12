package com.crimsonwarpedcraft.vibebuilder.service;

import com.crimsonwarpedcraft.vibebuilder.ai.PromptBuilder;
import com.crimsonwarpedcraft.vibebuilder.ai.ResponseParser;
import com.crimsonwarpedcraft.vibebuilder.config.ConfigManager;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Calls the Gemini API asynchronously and parses the result into block
 * placements. Requests use JSON response mode plus explicit timeouts, and
 * the heavy parse/fill-expansion work happens off the main server thread.
 */
public class GeminiService {
    private final ConfigManager configManager;
    private final HttpClient client;
    private final Gson gson;

    public GeminiService(ConfigManager configManager) {
        this.configManager = configManager;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();
    }

    /** Generates a structure for the given user prompt. Runs fully async. */
    public CompletableFuture<ResponseParser.Result> generateStructure(String userPrompt) {
        String apiKey = configManager.getGeminiApiKey();
        if (apiKey == null || apiKey.isBlank() || apiKey.contains("YOUR_API_KEY")) {
            return CompletableFuture.failedFuture(new IllegalStateException(
                    "No Gemini API key configured. Set gemini_api_key in "
                            + "plugins/VibeBuilder/config.yml"));
        }

        String model = configManager.getGeminiModel();
        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent";

        JsonObject requestBody = new JsonObject();
        requestBody.add("systemInstruction", textContent(
                PromptBuilder.systemInstruction(configManager.getExtraInstructions())));

        JsonArray contents = new JsonArray();
        JsonObject content = textContent(userPrompt);
        content.addProperty("role", "user");
        contents.add(content);
        requestBody.add("contents", contents);

        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("temperature", configManager.getTemperature());
        generationConfig.addProperty("maxOutputTokens", configManager.getMaxOutputTokens());
        generationConfig.addProperty("responseMimeType", "application/json");
        requestBody.add("generationConfig", generationConfig);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(configManager.getRequestTimeoutSeconds()))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(requestBody)))
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new RuntimeException(
                                "Gemini API error (HTTP " + response.statusCode() + "): "
                                        + extractApiError(response.body()));
                    }
                    String text = extractText(response.body());
                    return ResponseParser.parse(text, configManager.getMaxTotalBlocks());
                });
    }

    private static JsonObject textContent(String text) {
        JsonObject part = new JsonObject();
        part.addProperty("text", text);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        return content;
    }

    private String extractText(String jsonResponse) {
        JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();
        JsonArray candidates = root.getAsJsonArray("candidates");
        if (candidates == null || candidates.isEmpty()) {
            throw new RuntimeException("Gemini returned no candidates (possibly blocked). "
                    + "Try rephrasing the prompt.");
        }

        JsonObject candidate = candidates.get(0).getAsJsonObject();
        JsonElement finishReason = candidate.get("finishReason");
        if (finishReason != null && "MAX_TOKENS".equals(finishReason.getAsString())) {
            throw new RuntimeException("Gemini ran out of output tokens before finishing. "
                    + "Try a smaller scale, or raise generation.max_output_tokens.");
        }

        JsonObject contentObj = candidate.getAsJsonObject("content");
        if (contentObj == null || contentObj.getAsJsonArray("parts") == null
                || contentObj.getAsJsonArray("parts").isEmpty()) {
            throw new RuntimeException("Gemini returned an empty response"
                    + (finishReason != null ? " (finishReason: "
                    + finishReason.getAsString() + ")" : "") + ".");
        }

        StringBuilder text = new StringBuilder();
        for (JsonElement partEl : contentObj.getAsJsonArray("parts")) {
            JsonObject part = partEl.getAsJsonObject();
            if (part.has("text")) {
                text.append(part.get("text").getAsString());
            }
        }
        return text.toString();
    }

    private String extractApiError(String body) {
        try {
            JsonObject root = JsonParser.parseString(body).getAsJsonObject();
            JsonObject error = root.getAsJsonObject("error");
            if (error != null && error.has("message")) {
                return error.get("message").getAsString();
            }
        } catch (RuntimeException ignored) {
            // Fall through to raw body snippet.
        }
        return body.length() <= 300 ? body : body.substring(0, 300) + "...";
    }
}
