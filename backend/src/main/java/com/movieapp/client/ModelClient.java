package com.movieapp.client;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Calls the FastAPI model service. Never throws: on any failure it returns a safe fallback. */
@Component
public class ModelClient {
    public record Result(Double score, String decision, String reason) {}
    public record Recommendation(List<Integer> items, String source) {}

    private static final Logger log = LoggerFactory.getLogger(ModelClient.class);
    private static final Set<String> DECISIONS = Set.of("PUBLISH", "PENDING", "BLOCK");

    private final RestClient rest;

    public ModelClient(@Value("${model.service.url}") String baseUrl) {
        var http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.rest = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    /** Fake-review check. Fallback = PENDING (a human checks it later). */
    public Result check(String text) {
        try {
            Result r = rest.post()
                    .uri("/predict-review")
                    .body(Map.of("text", text))
                    .retrieve()
                    .body(Result.class);
            if (r != null && r.decision() != null && DECISIONS.contains(r.decision())) {
                return r;
            }
        } catch (Exception e) {
            log.warn("Model service failed, saving review as PENDING: {}", e.getMessage());
        }
        return new Result(null, "PENDING", "service_down");
    }

    /** Recommended modelIdx list. Fallback = empty list (the caller then uses popular movies). */
    public List<Integer> recommend(List<Integer> history, List<Integer> exclude, int genderI, int ageI, int occI, int n) {
        try {
            Recommendation r = rest.post()
                    .uri("/recommend")
                    .body(Map.of("history", history, "exclude", exclude, "genderI", genderI,
                            "ageI", ageI, "occI", occI, "n", n))
                    .retrieve()
                    .body(Recommendation.class);
            if (r != null && r.items() != null) return r.items();
        } catch (Exception e) {
            log.warn("Model service failed, using popular movies: {}", e.getMessage());
        }
        return List.of();
    }
}
