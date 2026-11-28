package com.rupali.spendwise.service;

import com.rupali.spendwise.entity.Category;
import com.rupali.spendwise.entity.Expense;
import com.rupali.spendwise.entity.PaymentMode;
import com.rupali.spendwise.exception.BadRequestException;
import com.rupali.spendwise.exception.ResourceNotFoundException;
import com.rupali.spendwise.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseService expenseService;

    @Test
    void exportCsv_escapesCommasAndQuotes() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 30);
        Expense e = new Expense("Dinner, friends", new BigDecimal("850.50"), Category.FOOD, PaymentMode.UPI,
                LocalDate.of(2026, 11, 5));
        e.setNote("said \"thanks\"");
        when(expenseRepository.findByExpenseDateBetweenOrderByExpenseDateAsc(from, to)).thenReturn(List.of(e));

        String csv = expenseService.exportCsv(from, to);

        assertThat(csv).startsWith("Date,Title,Category,Payment Mode,Amount,Note\n");
        assertThat(csv).contains("2026-11-05,\"Dinner, friends\",FOOD,UPI,850.50,\"said \"\"thanks\"\"\"");
    }

    @Test
    void search_withFromAfterTo_isRejected() {
        assertThatThrownBy(() -> expenseService.search(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1),
                null, null, null))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void delete_missingExpense_throwsNotFound() {
        when(expenseRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.delete(42L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
