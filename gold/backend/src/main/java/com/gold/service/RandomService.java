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
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * External system #2: Random.org.
 *
 * Asks Random.org for true random integers. To save the free Developer quota
 * (1,000 requests and 250,000 bits a day), numbers are fetched in batches and kept in a
 * cache, one pool per range (for example 1-6 for a small dice range, 1-10000 for loot).
 * A game takes numbers from the pool and only calls Random.org again when the pool runs low.
 *
 * If there is no API key, the quota is used up, or the request fails, it falls back to
 * Java's SecureRandom so the game never breaks. After a failure it waits a minute before
 * trying Random.org again, so players don't wait for a timeout on every roll.
 *
 * This runs only on the server, so the API key is never sent to the browser.
 */
@Service
public class RandomService {

    public static final String SOURCE_RANDOM_ORG = "RANDOM_ORG";
    public static final String SOURCE_LOCAL = "LOCAL";

    /** The numbers plus where they came from (shown in the UI). */
    public record RandomResult(List<Integer> values, String source) { }

    private static final Logger log = LoggerFactory.getLogger(RandomService.class);
    private static final Duration RETRY_AFTER_FAILURE = Duration.ofMinutes(1);
    /** Random.org's limit for one generateIntegers request. */
    private static final int MAX_BATCH = 10_000;

    private final SecureRandom secureRandom = new SecureRandom();
    private final RestClient restClient;
    private final String apiKey;
    private final int batchSize;

    /** Cached Random.org numbers, one queue per "min:max" range. */
    private final Map<String, Deque<Integer>> pools = new HashMap<>();
    private Instant randomOrgPausedUntil = Instant.MIN;

    public RandomService(@Value("${randomorg.api-key:}") String apiKey,
                         @Value("${randomorg.url}") String url,
                         @Value("${randomorg.batch-size:100}") int batchSize) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.batchSize = Math.max(1, Math.min(MAX_BATCH, batchSize));
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(3000);
        this.restClient = RestClient.builder().baseUrl(url).requestFactory(factory).build();
        log.info(this.apiKey.isEmpty()
                ? "Random.org: no API key set, using SecureRandom only."
                : "Random.org: API key found, batch size " + this.batchSize + ".");
    }

    /** Returns `count` random integers between min and max (both inclusive). */
    public synchronized RandomResult ints(int count, int min, int max) {
        if (!apiKey.isEmpty() && Instant.now().isAfter(randomOrgPausedUntil)) {
            Deque<Integer> pool = pools.computeIfAbsent(min + ":" + max, k -> new ArrayDeque<>());
            try {
                if (pool.size() < count) {
                    int need = Math.min(MAX_BATCH, Math.max(batchSize, count - pool.size()));
                    pool.addAll(fromRandomOrg(need, min, max));
                }
                List<Integer> values = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    values.add(pool.poll());
                }
                return new RandomResult(values, SOURCE_RANDOM_ORG);
            } catch (Exception e) {
                randomOrgPausedUntil = Instant.now().plus(RETRY_AFTER_FAILURE);
                log.warn("Random.org failed, using SecureRandom for the next minute: {}", e.getMessage());
            }
        }
        List<Integer> values = new ArrayList<>(count);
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

        JsonNode result = response.path("result");
        List<Integer> values = new ArrayList<>(count);
        for (JsonNode n : result.path("random").path("data")) {
            values.add(n.asInt());
        }
        if (values.size() != count) {
            throw new IllegalStateException("Random.org returned " + values.size() + " numbers instead of " + count);
        }
        log.info("Random.org: fetched {} numbers for range {}-{} (requests left today: {}, bits left: {})",
                count, min, max, result.path("requestsLeft").asText("?"), result.path("bitsLeft").asText("?"));
        return values;
    }
}
