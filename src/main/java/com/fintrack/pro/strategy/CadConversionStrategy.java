package com.fintrack.pro.strategy;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CadConversionStrategy implements CurrencyConversionStrategy {

    @Override
    public String getCurrencyCode() {
        return "CAD";
    }

    @Override
    public BigDecimal toCad(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal fromCad(BigDecimal cadAmount) {
        return cadAmount.setScale(2, RoundingMode.HALF_UP);
    }
}