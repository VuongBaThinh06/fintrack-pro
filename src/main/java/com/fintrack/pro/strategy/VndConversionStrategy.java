package com.fintrack.pro.strategy;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class VndConversionStrategy implements CurrencyConversionStrategy {

    private static final BigDecimal VND_PER_CAD = new BigDecimal("18500.00");

    @Override
    public String getCurrencyCode() {
        return "VND";
    }

    @Override
    public BigDecimal toCad(BigDecimal amount) {
        return amount.divide(VND_PER_CAD, 2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal fromCad(BigDecimal cadAmount) {
        return cadAmount.multiply(VND_PER_CAD).setScale(2, RoundingMode.HALF_UP);
    }
}