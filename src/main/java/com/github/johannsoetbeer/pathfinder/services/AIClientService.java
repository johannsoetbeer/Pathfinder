package com.github.johannsoetbeer.pathfinder.services;

import com.github.johannsoetbeer.pathfinder.settings.PathfinderSettingsState;
import org.jetbrains.annotations.NotNull;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class AIClientService {

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public CompletableFuture<String> callGemini(String prompt) {
        String apiKey = PathfinderSettingsState.getInstance().apiKey;

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
        String jsonBody = getString(prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            JsonObject jsonResponse = JsonParser.parseString(response.body()).getAsJsonObject();

                            return jsonResponse
                                    .getAsJsonArray("candidates").get(0).getAsJsonObject()
                                    .getAsJsonObject("content")
                                    .getAsJsonArray("parts").get(0).getAsJsonObject()
                                    .get("text").getAsString();
                        } catch (Exception e) {
                            return "Parsing error with GSON: " + e.getMessage();
                        }
                    }
                    return "Error: " + response.statusCode();
                });
    }

    private static @NotNull String getString(String prompt) {
        String escapedPrompt = prompt.replace("\"", "\\\"");
        String systemInstruction = "You are Pathfinder, an AI coding assistant. " +
                "Provide a brief, motivating introduction for the user's project idea. " +
                "Then, generate a structured checklist of development tasks using the format '- [ ] Task description'. " +
                "Keep it concise and actionable. End with a sentence inviting the user to ask further questions.";

        String fullPrompt = systemInstruction + "\\n\\nUser Idea: " + escapedPrompt;
        return "{\"contents\": [{\"parts\":[{\"text\": \"" + fullPrompt + "\"}]}]}";
    }
}
