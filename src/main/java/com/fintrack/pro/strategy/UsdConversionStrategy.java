package com.fintrack.pro.strategy;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class UsdConversionStrategy implements CurrencyConversionStrategy {

    private static final BigDecimal USD_TO_CAD_RATE = new BigDecimal("1.38");

    @Override
    public String getCurrencyCode() {
        return "USD";
    }

    @Override
    public BigDecimal toCad(BigDecimal amount) {
        return amount.multiply(USD_TO_CAD_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal fromCad(BigDecimal cadAmount) {
        return cadAmount.divide(USD_TO_CAD_RATE, 2, RoundingMode.HALF_UP);
    }
}