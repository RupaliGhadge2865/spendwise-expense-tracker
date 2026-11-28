package com.rupali.spendwise.repository;

import com.rupali.spendwise.dto.CategoryTotal;
import com.rupali.spendwise.entity.Category;
import com.rupali.spendwise.entity.Expense;
import com.rupali.spendwise.entity.PaymentMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs the real JPQL / Criteria queries against an in-memory H2 database. */
@DataJpaTest
class ExpenseRepositoryTest {

    private static final LocalDate NOV_1 = LocalDate.of(2026, 11, 1);
    private static final LocalDate NOV_30 = LocalDate.of(2026, 11, 30);

    @Autowired
    private ExpenseRepository repository;

    @BeforeEach
    void seed() {
        repository.saveAll(List.of(
                new Expense("Groceries", new BigDecimal("2500.00"), Category.FOOD, PaymentMode.UPI, LocalDate.of(2026, 11, 3)),
                new Expense("Pizza night", new BigDecimal("900.00"), Category.FOOD, PaymentMode.CARD, LocalDate.of(2026, 11, 8)),
                new Expense("Train to Mumbai", new BigDecimal("1200.00"), Category.TRAVEL, PaymentMode.UPI, LocalDate.of(2026, 11, 15)),
                new Expense("Electricity bill", new BigDecimal("1800.00"), Category.BILLS, PaymentMode.NET_BANKING, LocalDate.of(2026, 11, 20)),
                // October: must be excluded from November totals
                new Expense("Old groceries", new BigDecimal("5000.00"), Category.FOOD, PaymentMode.CASH, LocalDate.of(2026, 10, 28))));
    }

    @Test
    void sumByCategory_groupsWithinRange_highestFirst() {
        List<CategoryTotal> totals = repository.sumByCategory(NOV_1, NOV_30);

        assertThat(totals).hasSize(3);
        assertThat(totals.get(0).category()).isEqualTo(Category.FOOD);
        assertThat(totals.get(0).total()).isEqualByComparingTo("3400.00");
        assertThat(totals.get(0).count()).isEqualTo(2L);
    }

    @Test
    void sumBetween_ignoresOtherMonths() {
        assertThat(repository.sumBetween(NOV_1, NOV_30)).isEqualByComparingTo("6400.00");
    }

    @Test
    void sumBetween_withNoExpenses_returnsNull() {
        assertThat(repository.sumBetween(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31))).isNull();
    }

    @Test
    void specification_filtersByCategoryAndKeyword() {
        Page<Expense> page = repository.findAll(
                ExpenseSpecifications.withFilters(NOV_1, NOV_30, Category.FOOD, "pizza"), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getTitle()).isEqualTo("Pizza night");
    }
}
