package com.fintrack.pro.service;

import com.fintrack.pro.dto.*;
import com.fintrack.pro.model.*;
import com.fintrack.pro.repository.*;
import com.fintrack.pro.strategy.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final CurrencyStrategyFactory currencyStrategyFactory;
    private final CategorizationStrategyFactory categorizationStrategyFactory;

    public TransactionService(
            AccountRepository accountRepository,
            CategoryRepository categoryRepository,
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository,
            CurrencyStrategyFactory currencyStrategyFactory,
            CategorizationStrategyFactory categorizationStrategyFactory) {
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.currencyStrategyFactory = currencyStrategyFactory;
        this.categorizationStrategyFactory = categorizationStrategyFactory;
    }

    @Transactional(readOnly = true)
    public List<AccountSummaryResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(acc -> new AccountSummaryResponse(
                        acc.getId(),
                        acc.getName(),
                        acc.getAccountType(),
                        acc.getCurrency(),
                        acc.getBalance()
                ))
                .toList();
    }

    @Transactional
    public TransactionResponse recordTransaction(CreateTransactionRequest request) {
        Account account = accountRepository.findById(request.accountId())
                .orElseThrow(() -> new NoSuchElementException("Account not found: " + request.accountId()));

        String txCurrency = (request.currency() == null || request.currency().isBlank())
                ? account.getCurrency()
                : request.currency().trim().toUpperCase();

        CategorizationResult catResult;
        if (request.categoryName() != null && !request.categoryName().isBlank()) {
            catResult = new CategorizationResult(request.categoryName().trim(), "MANUAL");
        } else {
            catResult = categorizationStrategyFactory.categorize(request.description());
        }

        Category category = categoryRepository.findByNameIgnoreCase(catResult.categoryName())
                .orElseGet(() -> categoryRepository.findByNameIgnoreCase("Uncategorized")
                        .orElseThrow(() -> new IllegalStateException("Default category 'Uncategorized' missing")));

        BigDecimal convertedCad = currencyStrategyFactory.convert(request.amount(), txCurrency, "CAD");
        BigDecimal accountCurrencyAmount = currencyStrategyFactory.convert(request.amount(), txCurrency, account.getCurrency());

        if ("INCOME".equalsIgnoreCase(category.getType())) {
            account.setBalance(account.getBalance().add(accountCurrencyAmount));
        } else {
            account.setBalance(account.getBalance().subtract(accountCurrencyAmount));
        }
        accountRepository.save(account);

        Transaction tx = new Transaction();
        tx.setAccount(account);
        tx.setCategory(category);
        tx.setAmount(request.amount());
        tx.setOriginalCurrency(txCurrency);
        tx.setConvertedAmount(convertedCad);
        tx.setDescription(request.description().trim());
        tx.setCategorizationSource(catResult.source());
        tx.setTransactionDate(request.transactionDate() != null ? request.transactionDate() : LocalDate.now());

        Transaction saved = transactionRepository.save(tx);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByDateRange(Long accountId, LocalDate startDate, LocalDate endDate) {
        if (!accountRepository.existsById(accountId)) {
            throw new NoSuchElementException("Account not found: " + accountId);
        }
        return transactionRepository
                .findByAccountIdAndTransactionDateBetweenOrderByTransactionDateDesc(accountId, startDate, endDate)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MonthlyAnalyticsResponse getMonthlyAnalytics(Long accountId, String month) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NoSuchElementException("Account not found: " + accountId));

        YearMonth ym = YearMonth.parse(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Object[]> rawRows = transactionRepository.summarizeMonthlyExpenseByCategory(accountId, start, end);
        Map<String, BigDecimal> budgetMap = budgetRepository
                .findByUserIdAndBudgetMonth(account.getUser().getId(), month)
                .stream()
                .collect(Collectors.toMap(
                        b -> b.getCategory().getName(),
                        Budget::getMonthlyLimit
                ));

        BigDecimal totalExpense = BigDecimal.ZERO;
        List<CategorySpendSummary> breakdown = new ArrayList<>();

        for (Object[] row : rawRows) {
            String categoryName = (String) row[0];
            BigDecimal spent = (BigDecimal) row[1];
            totalExpense = totalExpense.add(spent);

            BigDecimal limit = budgetMap.get(categoryName);
            if (limit != null) {
                BigDecimal remaining = limit.subtract(spent);
                String status = remaining.compareTo(BigDecimal.ZERO) < 0 ? "OVER_BUDGET" : "WITHIN_BUDGET";
                breakdown.add(new CategorySpendSummary(categoryName, spent, limit, remaining, status));
            } else {
                breakdown.add(new CategorySpendSummary(categoryName, spent, null, null, "NO_BUDGET"));
            }
        }

        return new MonthlyAnalyticsResponse(account.getId(), account.getName(), month, totalExpense, breakdown);
    }

    private TransactionResponse toResponse(Transaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getAccount().getId(),
                tx.getAccount().getName(),
                tx.getCategory().getName(),
                tx.getCategory().getType(),
                tx.getAmount(),
                tx.getOriginalCurrency(),
                tx.getConvertedAmount(),
                tx.getDescription(),
                tx.getCategorizationSource(),
                tx.getTransactionDate()
        );
    }
}