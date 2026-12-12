package com.fintrack.pro.strategy;

import java.util.Optional;

public interface CategorizationStrategy {
    Optional<CategorizationResult> categorize(String description);
}