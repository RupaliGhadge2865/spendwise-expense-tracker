package com.rupali.spendwise.service;

import com.rupali.spendwise.dto.CategoryTotal;
import com.rupali.spendwise.dto.MonthlySummaryResponse;
import com.rupali.spendwise.entity.Category;
import com.rupali.spendwise.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    private static final YearMonth NOV = YearMonth.of(2026, 11);
    private static final YearMonth OCT = YearMonth.of(2026, 10);

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private BudgetService budgetService;

    @InjectMocks
    private ReportService reportService;

    private void stubMonth(String novTotal, String octTotal) {
        LocalDate novFrom = NOV.atDay(1);
        LocalDate novTo = NOV.atEndOfMonth();
        when(expenseRepository.sumBetween(novFrom, novTo)).thenReturn(novTotal == null ? null : new BigDecimal(novTotal));
        when(expenseRepository.sumBetween(OCT.atDay(1), OCT.atEndOfMonth()))
                .thenReturn(octTotal == null ? null : new BigDecimal(octTotal));
        when(expenseRepository.countByExpenseDateBetween(novFrom, novTo)).thenReturn(3L);
        when(expenseRepository.sumByCategory(novFrom, novTo)).thenReturn(List.of(
                new CategoryTotal(Category.FOOD, new BigDecimal("6000.00"), 2L),
                new CategoryTotal(Category.TRAVEL, new BigDecimal("3000.00"), 1L)));
    }

    @Test
    void summary_underBudget_calculatesRemainingAndPercent() {
        stubMonth("9000.00", "12000.00");
        when(budgetService.findLimit(NOV)).thenReturn(Optional.of(new BigDecimal("12000.00")));

        MonthlySummaryResponse s = reportService.monthlySummary(NOV);

        assertThat(s.totalSpent()).isEqualByComparingTo("9000");
        assertThat(s.remaining()).isEqualByComparingTo("3000");
        assertThat(s.percentUsed()).isEqualByComparingTo("75.0");
        assertThat(s.overBudget()).isFalse();
        // 9000 vs 12000 last month = 25% less
        assertThat(s.changeFromPreviousPercent()).isEqualByComparingTo("-25.0");
        assertThat(s.byCategory()).hasSize(2);
        assertThat(s.byCategory().get(0).category()).isEqualTo(Category.FOOD);
    }

    @Test
    void summary_overBudget_isFlagged() {
        stubMonth("9000.00", "12000.00");
        when(budgetService.findLimit(NOV)).thenReturn(Optional.of(new BigDecimal("8000.00")));

        MonthlySummaryResponse s = reportService.monthlySummary(NOV);

        assertThat(s.overBudget()).isTrue();
        assertThat(s.remaining()).isEqualByComparingTo("-1000");
        assertThat(s.percentUsed()).isEqualByComparingTo("112.5");
    }

    @Test
    void summary_withoutBudgetOrPreviousSpending_leavesOptionalFieldsNull() {
        stubMonth("9000.00", null);
        when(budgetService.findLimit(NOV)).thenReturn(Optional.empty());

        MonthlySummaryResponse s = reportService.monthlySummary(NOV);

        assertThat(s.budget()).isNull();
        assertThat(s.remaining()).isNull();
        assertThat(s.percentUsed()).isNull();
        assertThat(s.previousMonthSpent()).isEqualByComparingTo("0");
        assertThat(s.changeFromPreviousPercent()).isNull();
    }
}
