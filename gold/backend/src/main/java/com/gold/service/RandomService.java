package com.gold.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * External system #2: Random.org.
 * Asks Random.org for true random integers. If there is no API key, the daily quota is used up,
 * or the request fails, it falls back to Java's SecureRandom so the game never breaks.
 */
@Service
public class RandomService {

    public static final String SOURCE_RANDOM_ORG = "RANDOM_ORG";
    public static final String SOURCE_LOCAL = "LOCAL";

    /** The numbers plus where they came from (shown in the UI). */
    public record RandomResult(List<Integer> values, String source) { }

    private static final Logger log = LoggerFactory.getLogger(RandomService.class);

    private final SecureRandom secureRandom = new SecureRandom();
    private final RestClient restClient;
    private final String apiKey;

    public RandomService(@Value("${randomorg.api-key:}") String apiKey,
                         @Value("${randomorg.url}") String url) {
        this.apiKey = apiKey;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(3000);
        this.restClient = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    /** Returns `count` random integers between min and max (both inclusive). */
    public RandomResult ints(int count, int min, int max) {
        if (apiKey != null && !apiKey.isBlank()) {
            try {
                return new RandomResult(fromRandomOrg(count, min, max), SOURCE_RANDOM_ORG);
            } catch (Exception e) {
                log.warn("Random.org failed, using SecureRandom instead: {}", e.getMessage());
            }
        }
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            values.add(min + secureRandom.nextInt(max - min + 1));
        }
        return new RandomResult(values, SOURCE_LOCAL);
    }

    /** JSON-RPC call to Random.org's generateIntegers method. Docs: https://api.random.org/json-rpc/4 */
    private List<Integer> fromRandomOrg(int count, int min, int max) {
        Map<String, Object> body = Map.of(
                "jsonrpc", "2.0",
                "method", "generateIntegers",
                "params", Map.of(
                        "apiKey", apiKey,
                        "n", count,
                        "min", min,
                        "max", max,
                        "replacement", true),
                "id", 1);

        JsonNode response = restClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        if (response == null || response.has("error")) {
            String msg = response == null ? "empty response" : response.get("error").path("message").asText();
            throw new IllegalStateException(msg);
        }

        List<Integer> values = new ArrayList<>();
        for (JsonNode n : response.path("result").path("random").path("data")) {
            values.add(n.asInt());
        }
        if (values.size() != count) {
            throw new IllegalStateException("Random.org returned " + values.size() + " numbers");
        }
        return values;
    }
}
