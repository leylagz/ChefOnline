package com.chefonline.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import java.util.ArrayList;
import java.util.Base64;

@Service
@Slf4j
public class GeminiService {

    private final RestClient restClient;
    private final String apiUrl;
    private final String model;

    public GeminiService(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.api.url}") String apiUrl,
            @Value("${gemini.api.model}") String model) {

        this.apiUrl = apiUrl;
        this.model = model;

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        JdkClientHttpRequestFactory factory =
                new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(Duration.ofSeconds(60));

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .defaultHeader("x-goog-api-key", apiKey)
                .build();
    }

    public String generateContent(String prompt) {

        return generateContent(prompt, null);
    }

    public String generateContent(
            String prompt, JsonNode schema) {

        return generateContent(prompt, schema, null, null);
    }

    public String generateContent(
            String prompt,
            JsonNode schema,
            byte[] image,
            String mimeType) {

        Map<String, Object> requestBody =
                new java.util.HashMap<>();

        List<Map<String, Object>> parts =
                new ArrayList<>();

        parts.add(Map.of("text", prompt));

        if (image != null) {

            parts.add(Map.of(
                    "inline_data", Map.of(
                            "mime_type", mimeType,
                            "data", Base64.getEncoder()
                                    .encodeToString(image)
                    )
            ));
        }

        requestBody.put(
                "contents", List.of(
                        Map.of("parts", parts)
                )
        );

        if (schema != null) {

            requestBody.put("generationConfig", Map.of(
                    "responseMimeType", "application/json",
                    "responseJsonSchema", schema
            ));
        }

        JsonNode response;

        try {
            response = restClient.post()
                    .uri(apiUrl
                                    + "/models/{model}:generateContent",
                            model)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);

        } catch (RestClientResponseException e) {

            log.error("Gemini API error: HTTP {}",
                    e.getStatusCode().value());

            if (e.getStatusCode().value() == 429) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Gemini API limit exceeded");
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini API request failed");

        } catch (RestClientException e) {

            log.error("Gemini API connection failed");

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Gemini API is unavailable");
        }

        if (response == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Empty Gemini response");
        }

        JsonNode candidate =
                response.path("candidates").path(0);

        if (!"STOP".equals(
                candidate.path("finishReason").asText())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Incomplete Gemini response");
        }

        StringBuilder result = new StringBuilder();

        for (JsonNode part :
                candidate.path("content").path("parts")) {

            if (!part.path("thought").asBoolean(false)
                    && part.hasNonNull("text")) {

                result.append(part.path("text").asText());
            }
        }

        if (result.toString().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini returned no content");
        }

        log.info("Gemini content generated successfully");

        return result.toString();
    }
}
