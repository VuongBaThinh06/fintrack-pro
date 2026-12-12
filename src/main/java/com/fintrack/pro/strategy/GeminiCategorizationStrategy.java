package com.fintrack.pro.strategy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class GeminiCategorizationStrategy implements CategorizationStrategy {

    private static final Logger log = LoggerFactory.getLogger(GeminiCategorizationStrategy.class);
    private static final Set<String> VALID_CATEGORIES = Set.of(
            "Dining", "Transit", "Groceries", "Software & Tech", "Utilities", "Salary", "Uncategorized"
    );
    private static final Pattern TEXT_FIELD_PATTERN = Pattern.compile("\"text\"\\s*:\\s*\"([^\"]+)\"");

    private final String apiKey;
    private final String model;
    private final HttpClient httpClient;

    public GeminiCategorizationStrategy(
            @Value("${gemini.api.key:}") String apiKey,
            @Value("${gemini.api.model:gemini-2.5-flash}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .build();
    }

    @Override
    public Optional<CategorizationResult> categorize(String description) {
        if (apiKey == null || apiKey.isBlank() || description == null || description.isBlank()) {
            return Optional.empty();
        }
        try {
            String prompt = "Classify this financial transaction into strictly ONE category from: "
                    + "Dining, Transit, Groceries, Software & Tech, Utilities, Salary, Uncategorized. "
                    + "Reply with ONLY the exact category name. Transaction: " + description;

            String payload = """
                    {
                      "contents": [{"parts": [{"text": "%s"}]}],
                      "generationConfig": {"temperature": 0.0, "maxOutputTokens": 20}
                    }
                    """.formatted(escapeJson(prompt));

            String endpoint = String.format(
                    "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s",
                    model, apiKey.trim()
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Gemini API returned HTTP {}, falling back to rule engine", response.statusCode());
                return Optional.empty();
            }

            Matcher matcher = TEXT_FIELD_PATTERN.matcher(response.body());
            if (matcher.find()) {
                String rawCategory = matcher.group(1).replace("\\n", "").trim();
                for (String valid : VALID_CATEGORIES) {
                    if (valid.equalsIgnoreCase(rawCategory)) {
                        return Optional.of(new CategorizationResult(valid, "GEMINI_AI"));
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("Gemini categorization unavailable ({}), triggering deterministic fallback", ex.getMessage());
        }
        return Optional.empty();
    }

    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }
}