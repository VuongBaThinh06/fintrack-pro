package com.fintrack.pro;

import com.fintrack.pro.strategy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyStrategyTest {

    private CurrencyStrategyFactory factory;

    @BeforeEach
    void setUp() {
        factory = new CurrencyStrategyFactory(List.of(
                new CadConversionStrategy(),
                new UsdConversionStrategy(),
                new VndConversionStrategy()
        ));
    }

    @Test
    @DisplayName("Converts USD to CAD using exact BigDecimal multiplication")
    void shouldConvertUsdToCad() {
        BigDecimal result = factory.convert(new BigDecimal("100.00"), "USD", "CAD");
        assertEquals(new BigDecimal("138.00"), result);
    }

    @Test
    @DisplayName("Converts VND to CAD with HALF_UP rounding")
    void shouldConvertVndToCad() {
        BigDecimal result = factory.convert(new BigDecimal("185000.00"), "VND", "CAD");
        assertEquals(new BigDecimal("10.00"), result);
    }

    @Test
    @DisplayName("Preserves exact value when source and target currencies match")
    void shouldReturnSameScaleForSameCurrency() {
        BigDecimal result = factory.convert(new BigDecimal("49.95"), "CAD", "CAD");
        assertEquals(new BigDecimal("49.95"), result);
    }

    @Test
    @DisplayName("Throws IllegalArgumentException for unsupported currency codes")
    void shouldRejectUnsupportedCurrency() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.convert(new BigDecimal("50.00"), "EUR", "CAD"));
    }
}