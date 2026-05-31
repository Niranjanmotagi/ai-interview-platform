package com.aimock.interview.ai;

import com.aimock.interview.common.exception.AiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Real provider backed by Google's Gemini {@code generateContent} REST endpoint.
 * Constructed (not component-scanned) by {@link AiConfig} only when an API key is
 * present, so the bean never exists in keyless/test environments.
 */
public class GeminiAiClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiAiClient.class);

    private final AiProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public GeminiAiClient(AiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) properties.getTimeout().toMillis());
        factory.setReadTimeout((int) properties.getTimeout().toMillis());

        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .requestFactory(factory)
                .build();
    }

    @Override
    public boolean mock() {
        return false;
    }

    @Override
    public String complete(AiPrompt prompt) {
        String uri = "/v1beta/models/%s:generateContent?key=%s"
                .formatted(properties.getModel(), properties.getApiKey());
        try {
            String raw = restClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(buildRequestBody(prompt))
                    .retrieve()
                    .body(String.class);
            return extractText(raw);
        } catch (RestClientException ex) {
            log.error("Gemini request failed for task {}: {}", prompt.task(), ex.getMessage());
            throw new AiException("AI provider request failed", ex);
        }
    }

    private Map<String, Object> buildRequestBody(AiPrompt prompt) {
        String text = (prompt.systemInstruction() == null ? "" : prompt.systemInstruction() + "\n\n")
                + prompt.userPrompt();

        Map<String, Object> content = Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", text)));

        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", properties.getTemperature());
        if (prompt.expectsJson()) {
            generationConfig.put("responseMimeType", "application/json");
        }

        return Map.of(
                "contents", List.of(content),
                "generationConfig", generationConfig);
    }

    private String extractText(String raw) {
        try {
            JsonNode root = objectMapper.readTree(raw);
            JsonNode textNode = root.path("candidates").path(0)
                    .path("content").path("parts").path(0).path("text");
            if (textNode.isMissingNode() || textNode.isNull()) {
                throw new AiException("AI response contained no text candidate");
            }
            return textNode.asText();
        } catch (AiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiException("Failed to parse AI provider response", ex);
        }
    }
}
