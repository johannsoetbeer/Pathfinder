package com.github.johannsoetbeer.pathfinder.services;

import com.github.johannsoetbeer.pathfinder.settings.PathfinderSettingsState;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class AIClientService {

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public CompletableFuture<String> callGemini(String prompt) {
        String apiKey = PathfinderSettingsState.getInstance().apiKey;

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
        String escapedPrompt = prompt.replace("\"", "\\\"");
        String jsonBody = "{\"contents\": [{\"parts\":[{\"text\": \"" + escapedPrompt + "\"}]}]}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        String body = response.body();try {
                            int start = body.indexOf("\"text\": \"") + 9;
                            int end = body.lastIndexOf("\"");
                            if (start > 8 && end > start) {
                                String rawText = body.substring(start, end);
                                return rawText.replace("\\n", "\n").replace("\\\"", "\"");
                            }
                        } catch (Exception e) {
                            return "Error: " + e.getMessage();
                        }
                        return body;
                    } else {
                        return "Error: " + response.statusCode();
                    }
                });
    }
}
