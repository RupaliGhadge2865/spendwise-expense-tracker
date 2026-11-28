package com.rupali.spendwise.service;

import com.rupali.spendwise.dto.BudgetResponse;
import com.rupali.spendwise.entity.MonthlyBudget;
import com.rupali.spendwise.repository.MonthlyBudgetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Optional;

@Service
public class BudgetService {

    private final MonthlyBudgetRepository budgetRepository;

    public BudgetService(MonthlyBudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    /** Creates the budget for the month, or updates it if one already exists (upsert). */
    @Transactional
    public BudgetResponse setBudget(YearMonth month, BigDecimal limitAmount) {
        String key = month.toString();
        MonthlyBudget budget = budgetRepository.findByMonth(key)
                .orElseGet(() -> new MonthlyBudget(key, limitAmount));
        budget.setLimitAmount(limitAmount);
        budgetRepository.save(budget);
        return new BudgetResponse(key, budget.getLimitAmount());
    }

    @Transactional(readOnly = true)
    public Optional<BigDecimal> findLimit(YearMonth month) {
        return budgetRepository.findByMonth(month.toString()).map(MonthlyBudget::getLimitAmount);
    }
}
