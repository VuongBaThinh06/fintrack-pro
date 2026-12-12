package com.fintrack.pro.strategy;

import org.springframework.stereotype.Component;

@Component
public class CategorizationStrategyFactory {

    private final GeminiCategorizationStrategy aiStrategy;
    private final RuleBasedCategorizationStrategy fallbackStrategy;

    public CategorizationStrategyFactory(
            GeminiCategorizationStrategy aiStrategy,
            RuleBasedCategorizationStrategy fallbackStrategy) {
        this.aiStrategy = aiStrategy;
        this.fallbackStrategy = fallbackStrategy;
    }

    public CategorizationResult categorize(String description) {
        return aiStrategy.categorize(description)
                .orElseGet(() -> fallbackStrategy.categorize(description)
                        .orElse(new CategorizationResult("Uncategorized", "RULE_FALLBACK")));
    }
}