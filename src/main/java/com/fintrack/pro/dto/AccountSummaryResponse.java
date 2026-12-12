package com.fintrack.pro.dto;

import java.math.BigDecimal;

public record AccountSummaryResponse(
        Long id,
        String name,
        String accountType,
        String currency,
        BigDecimal balance
) {}