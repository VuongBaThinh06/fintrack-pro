package com.fintrack.pro.strategy;

import java.math.BigDecimal;

public interface CurrencyConversionStrategy {
    String getCurrencyCode();
    BigDecimal toCad(BigDecimal amount);
    BigDecimal fromCad(BigDecimal cadAmount);
}