package com.fintrack.pro.strategy;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class CurrencyStrategyFactory {

    private final Map<String, CurrencyConversionStrategy> strategies;

    public CurrencyStrategyFactory(List<CurrencyConversionStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(
                        s -> s.getCurrencyCode().toUpperCase(),
                        Function.identity()
                ));
    }

    public CurrencyConversionStrategy getStrategy(String currencyCode) {
        if (currencyCode == null || currencyCode.isBlank()) {
            throw new IllegalArgumentException("Currency code must not be empty");
        }
        CurrencyConversionStrategy strategy = strategies.get(currencyCode.trim().toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported currency: " + currencyCode);
        }
        return strategy;
    }

    public BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return getStrategy(fromCurrency).toCad(amount);
        }
        BigDecimal cadAmount = getStrategy(fromCurrency).toCad(amount);
        return getStrategy(toCurrency).fromCad(cadAmount);
    }
}