package com.fintrack.pro;

import com.fintrack.pro.strategy.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CategorizationStrategyTest {

    private final RuleBasedCategorizationStrategy ruleStrategy = new RuleBasedCategorizationStrategy();

    @Test
    @DisplayName("Classifies known Canadian merchants via deterministic keyword rules")
    void shouldCategorizeKnownMerchantsWithRuleEngine() {
        assertEquals("Dining", ruleStrategy.categorize("TIM HORTONS #1042 TORONTO").orElseThrow().categoryName());
        assertEquals("Transit", ruleStrategy.categorize("PRESTO MONTHLY PASS").orElseThrow().categoryName());
        assertEquals("Groceries", ruleStrategy.categorize("NO FRILLS DUNDAS WEST").orElseThrow().categoryName());
        assertEquals("Software & Tech", ruleStrategy.categorize("GITHUB PRO PLAN").orElseThrow().categoryName());
    }

    @Test
    @DisplayName("Falls back to Uncategorized when merchant keywords do not match")
    void shouldDefaultToUncategorizedForUnknownMerchant() {
        CategorizationResult result = ruleStrategy.categorize("RANDOM LOCAL SHOP 999").orElseThrow();
        assertEquals("Uncategorized", result.categoryName());
        assertEquals("RULE_FALLBACK", result.source());
    }

    @Test
    @DisplayName("Uses Gemini AI classification when LLM response is available")
    void shouldPrioritizeGeminiAiWhenAvailable() {
        GeminiCategorizationStrategy stubAi = new GeminiCategorizationStrategy("", "gemini-2.5-flash") {
            @Override
            public Optional<CategorizationResult> categorize(String description) {
                return Optional.of(new CategorizationResult("Dining", "GEMINI_AI"));
            }
        };

        CategorizationStrategyFactory factory = new CategorizationStrategyFactory(stubAi, ruleStrategy);
        CategorizationResult result = factory.categorize("CHIPOTLE MEXICAN GRILL");

        assertEquals("Dining", result.categoryName());
        assertEquals("GEMINI_AI", result.source());
    }

    @Test
    @DisplayName("Seamlessly falls back to rule engine when Gemini AI is unavailable")
    void shouldFallbackToRuleEngineWhenGeminiFails() {
        GeminiCategorizationStrategy unavailableAi = new GeminiCategorizationStrategy("", "gemini-2.5-flash") {
            @Override
            public Optional<CategorizationResult> categorize(String description) {
                return Optional.empty();
            }
        };

        CategorizationStrategyFactory factory = new CategorizationStrategyFactory(unavailableAi, ruleStrategy);
        CategorizationResult result = factory.categorize("STARBUCKS COFFEE #551");

        assertEquals("Dining", result.categoryName());
        assertEquals("RULE_FALLBACK", result.source());
    }
}