package com.fintrack.pro.dto;

import java.math.BigDecimal;
import java.util.List;

public record MonthlyAnalyticsResponse(
        Long accountId,
        String accountName,
        String month,
        BigDecimal totalExpenseCad,
        List<CategorySpendSummary> categoryBreakdown
) {}