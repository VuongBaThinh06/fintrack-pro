package com.fintrack.pro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
        Long id,
        Long accountId,
        String accountName,
        String category,
        String type,
        BigDecimal amount,
        String originalCurrency,
        BigDecimal convertedAmountCad,
        String description,
        String categorizationSource,
        LocalDate transactionDate
) {}