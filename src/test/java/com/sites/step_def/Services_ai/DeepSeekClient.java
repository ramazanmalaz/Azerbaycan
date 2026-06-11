package com.sites.step_def.Services_ai;

// Maven: com.fasterxml.jackson.core:jackson-databind

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;

public class DeepSeekClient {
    private final HttpClient http;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String apiKey;
    private final String baseUrl;

    public DeepSeekClient(String apiKey, String baseUrl) {
        this.apiKey = apiKey;
        this.baseUrl = (baseUrl == null || baseUrl.isBlank()) ? "https://api.deepseek.com" : baseUrl;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /** Non-stream çağrı: model ve prompt verip String cevap alın */
    public String sendTextAndGetString(String model, String prompt) throws IOException, InterruptedException {
        String endpoint = baseUrl + "/chat/completions";

        Map<String,Object> payload = Map.of(
                "model", model,
                "messages", new Object[] {
                        Map.of("role", "user", "content", prompt)
                },
                "stream", false
        );
        String body = mapper.writeValueAsString(payload);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        int sc = resp.statusCode();
        String respBody = resp.body();

        if (sc >= 200 && sc < 300) {
            JsonNode root = mapper.readTree(respBody);
            // Yaygın schema: choices[0].message.content
            if (root.has("choices") && root.get("choices").isArray() && root.get("choices").size() > 0) {
                JsonNode first = root.get("choices").get(0);
                if (first.has("message") && first.get("message").has("content")) {
                    return first.get("message").get("content").asText();
                }
                if (first.has("text")) {
                    return first.get("text").asText();
                }
                // streaming chunk format fallback: delta.content
                if (first.has("delta") && first.get("delta").has("content")) {
                    return first.get("delta").get("content").asText();
                }
                return first.toString();
            }
            // fallback: tüm body
            return respBody;
        } else {
            throw new IOException("HTTP " + sc + " - Body: " + respBody);
        }
    }

    /** Opsiyonel: /models endpoint'ini çağırıp hangi modellerin erişilebilir olduğunu listeleyin */
    public String listModels() throws IOException, InterruptedException {
        String endpoint = baseUrl + "/models";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + apiKey)
                .GET()
                .build();
        HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (r.statusCode() >= 200 && r.statusCode() < 300) return r.body();
        throw new IOException("List models failed: HTTP " + r.statusCode());
    }


    // main demo

}


