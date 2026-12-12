package com.fintrack.pro.repository;

import com.fintrack.pro.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Leverages composite B-Tree index: idx_transactions_account_date (account_id, transaction_date DESC)
    List<Transaction> findByAccountIdAndTransactionDateBetweenOrderByTransactionDateDesc(
            Long accountId, LocalDate startDate, LocalDate endDate);

    // Aggregates monthly spending per category using the composite index
    @Query("""
           SELECT t.category.name, SUM(t.convertedAmount)
           FROM Transaction t
           WHERE t.account.id = :accountId
             AND t.category.type = 'EXPENSE'
             AND t.transactionDate BETWEEN :startDate AND :endDate
           GROUP BY t.category.name
           ORDER BY SUM(t.convertedAmount) DESC
           """)
    List<Object[]> summarizeMonthlyExpenseByCategory(
            @Param("accountId") Long accountId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}