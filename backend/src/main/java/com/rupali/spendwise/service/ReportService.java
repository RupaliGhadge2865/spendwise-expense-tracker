package com.rupali.spendwise.service;

import com.rupali.spendwise.dto.CategoryTotal;
import com.rupali.spendwise.dto.MonthlySummaryResponse;
import com.rupali.spendwise.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class ReportService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final ExpenseRepository expenseRepository;
    private final BudgetService budgetService;

    public ReportService(ExpenseRepository expenseRepository, BudgetService budgetService) {
        this.expenseRepository = expenseRepository;
        this.budgetService = budgetService;
    }

    /**
     * Monthly dashboard: total spent, budget used, category breakdown
     * and change compared with the previous month.
     */
    @Transactional(readOnly = true)
    public MonthlySummaryResponse monthlySummary(YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();

        BigDecimal totalSpent = zeroIfNull(expenseRepository.sumBetween(from, to));
        long count = expenseRepository.countByExpenseDateBetween(from, to);
        List<CategoryTotal> byCategory = expenseRepository.sumByCategory(from, to);

        YearMonth previous = month.minusMonths(1);
        BigDecimal previousSpent = zeroIfNull(expenseRepository.sumBetween(previous.atDay(1), previous.atEndOfMonth()));

        BigDecimal budget = budgetService.findLimit(month).orElse(null);
        BigDecimal remaining = null;
        BigDecimal percentUsed = null;
        boolean overBudget = false;
        if (budget != null) {
            remaining = budget.subtract(totalSpent);
            percentUsed = percent(totalSpent, budget);
            overBudget = totalSpent.compareTo(budget) > 0;
        }

        BigDecimal change = previousSpent.signum() == 0
                ? null
                : percent(totalSpent.subtract(previousSpent), previousSpent);

        return new MonthlySummaryResponse(month.toString(), totalSpent, count, budget, remaining, percentUsed,
                overBudget, previousSpent, change, byCategory);
    }

    private static BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    /** part / whole * 100, rounded to 1 decimal place. */
    static BigDecimal percent(BigDecimal part, BigDecimal whole) {
        return part.multiply(HUNDRED).divide(whole, 1, RoundingMode.HALF_UP);
    }
}
