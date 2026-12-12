package com.fintrack.pro;

import com.fintrack.pro.dto.*;
import com.fintrack.pro.service.TransactionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TransactionServiceIntegrationTest {

    @Autowired
    private TransactionService transactionService;

    @Test
    @DisplayName("Records multi-currency USD expense into CAD account and converts balance accurately")
    void shouldRecordMultiCurrencyTransactionAndUpdateBalance() {
        BigDecimal initialBalance = transactionService.getAllAccounts().stream()
                .filter(a -> a.id().equals(1L))
                .findFirst()
                .orElseThrow()
                .balance();

        CreateTransactionRequest request = new CreateTransactionRequest(
                1L,
                new BigDecimal("10.00"),
                "USD",
                "GITHUB COPILOT RENEWAL",
                null,
                LocalDate.of(2026, 12, 12)
        );

        TransactionResponse response = transactionService.recordTransaction(request);

        assertNotNull(response.id());
        assertEquals("Software & Tech", response.category());
        assertEquals(new BigDecimal("13.80"), response.convertedAmountCad());

        BigDecimal updatedBalance = transactionService.getAllAccounts().stream()
                .filter(a -> a.id().equals(1L))
                .findFirst()
                .orElseThrow()
                .balance();

        assertEquals(initialBalance.subtract(new BigDecimal("13.80")), updatedBalance);
    }

    @Test
    @DisplayName("Aggregates monthly expenses by category and detects budget status")
    void shouldComputeMonthlyAnalyticsAndBudgetStatus() {
        // Seed data already has $14.75 Dining on account 1; add $350.00 to exceed the $350.00 Dining budget
        transactionService.recordTransaction(new CreateTransactionRequest(
                1L,
                new BigDecimal("350.00"),
                "CAD",
                "TEAM DINNER RESTAURANT",
                "Dining",
                LocalDate.of(2026, 12, 15)
        ));

        MonthlyAnalyticsResponse analytics = transactionService.getMonthlyAnalytics(1L, "2026-12");

        assertEquals("2026-12", analytics.month());
        CategorySpendSummary diningSummary = analytics.categoryBreakdown().stream()
                .filter(c -> c.category().equals("Dining"))
                .findFirst()
                .orElseThrow();

        assertEquals(new BigDecimal("364.75"), diningSummary.spentCad());
        assertEquals("OVER_BUDGET", diningSummary.budgetStatus());
    }

    @Test
    @DisplayName("Queries transactions within date range using composite index order")
    void shouldFetchTransactionsOrderedByDateDesc() {
        List<TransactionResponse> txs = transactionService.getTransactionsByDateRange(
                1L,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31)
        );

        assertFalse(txs.isEmpty());
        for (int i = 0; i < txs.size() - 1; i++) {
            assertFalse(txs.get(i).transactionDate().isBefore(txs.get(i + 1).transactionDate()));
        }
    }

    @Test
    @DisplayName("Throws NoSuchElementException when account ID does not exist")
    void shouldThrowWhenAccountDoesNotExist() {
        assertThrows(NoSuchElementException.class,
                () -> transactionService.getMonthlyAnalytics(999L, "2026-12"));
    }
}