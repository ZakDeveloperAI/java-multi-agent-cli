package com.zak.multiagent.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zak.multiagent.config.Config;
import com.zak.multiagent.errors.AgentException;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Role;
import com.zak.multiagent.strategy.RetryStrategy;
import com.zak.multiagent.util.Json;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;

public class GeminiClient implements LlmClient {

    private static final Logger log = Logger.getLogger(GeminiClient.class.getName());
    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final HttpClient http;
    private final String apiKey;
    private final String model;
    private final RetryStrategy retry;

    public GeminiClient(Config config, RetryStrategy retry) {
        this.apiKey = config.geminiApiKey();
        this.model = config.geminiModel();
        this.retry = retry;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    @Override
    public String complete(String systemPrompt, List<Message> history) {
        String body = buildBody(systemPrompt, history);
        String url = String.format(ENDPOINT, model);

        Exception last = null;
        for (int attempt = 1; attempt <= retry.maxAttempts(); attempt++) {
            try {
                return callOnce(url, body);
            } catch (Exception e) {
                last = e;
                log.warning("Tentativo " + attempt + " fallito: " + e.getMessage());
                sleep(retry.delayMillis(attempt));
            }
        }
        throw new AgentException("Il servizio AI non e' al momento disponibile, riprova piu' tardi.", last);
    }

    private String callOnce(String url, String body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) {
            throw new IllegalStateException("HTTP " + res.statusCode());
        }
        return extractText(res.body());
    }

    private String buildBody(String systemPrompt, List<Message> history) {
        ObjectNode root = Json.mapper().createObjectNode();

        ObjectNode sys = root.putObject("system_instruction");
        sys.putArray("parts").addObject().put("text", systemPrompt);

        ArrayNode contents = root.putArray("contents");
        for (Message m : history) {
            if (m.role() == Role.SYSTEM) {
                continue;
            }
            ObjectNode turn = contents.addObject();
            turn.put("role", m.role() == Role.ASSISTANT ? "model" : "user");
            turn.putArray("parts").addObject().put("text", m.text());
        }

        root.putObject("generationConfig").put("temperature", 0.2);
        return root.toString();
    }

    private String extractText(String json) {
        try {
            JsonNode root = Json.mapper().readTree(json);
            JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
            StringBuilder sb = new StringBuilder();
            for (JsonNode p : parts) {
                sb.append(p.path("text").asText(""));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new AgentException("Risposta dell'AI non leggibile.", e);
        }
    }

    private void sleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
