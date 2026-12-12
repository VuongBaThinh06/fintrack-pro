package com.fintrack.pro.strategy;

import org.springframework.stereotype.Component;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class RuleBasedCategorizationStrategy implements CategorizationStrategy {

    private static final Map<String, List<String>> KEYWORD_RULES = new LinkedHashMap<>();

    static {
        KEYWORD_RULES.put("Dining", List.of("tim hortons", "starbucks", "pho", "banh mi", "restaurant", "cafe", "uber eats", "pizza", "coffee"));
        KEYWORD_RULES.put("Transit", List.of("presto", "ttc", "uber", "lyft", "go transit", "shell", "esso", "parking"));
        KEYWORD_RULES.put("Groceries", List.of("no frills", "walmart", "metro", "loblaws", "costco", "freshco", "t&t", "supermarket"));
        KEYWORD_RULES.put("Software & Tech", List.of("github", "aws", "openai", "google cloud", "apple", "steam", "netflix", "spotify"));
        KEYWORD_RULES.put("Utilities", List.of("hydro", "rogers", "bell", "fido", "internet", "water", "electric", "rent"));
        KEYWORD_RULES.put("Salary", List.of("payroll", "salary", "direct deposit", "paycheque", "income", "stipend"));
    }

    @Override
    public Optional<CategorizationResult> categorize(String description) {
        if (description == null || description.isBlank()) {
            return Optional.of(new CategorizationResult("Uncategorized", "RULE_FALLBACK"));
        }
        String normalized = description.toLowerCase();
        for (Map.Entry<String, List<String>> entry : KEYWORD_RULES.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (normalized.contains(keyword)) {
                    return Optional.of(new CategorizationResult(entry.getKey(), "RULE_FALLBACK"));
                }
            }
        }
        return Optional.of(new CategorizationResult("Uncategorized", "RULE_FALLBACK"));
    }
}