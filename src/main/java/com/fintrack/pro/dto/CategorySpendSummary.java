package com.fintrack.pro.dto;

import java.math.BigDecimal;

public record CategorySpendSummary(
        String category,
        BigDecimal spentCad,
        BigDecimal monthlyLimitCad,
        BigDecimal remainingCad,
        String budgetStatus
) {}