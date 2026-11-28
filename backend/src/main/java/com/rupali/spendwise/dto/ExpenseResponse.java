package com.rupali.spendwise.dto;

import com.rupali.spendwise.entity.Category;
import com.rupali.spendwise.entity.Expense;
import com.rupali.spendwise.entity.PaymentMode;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        String title,
        BigDecimal amount,
        Category category,
        PaymentMode paymentMode,
        LocalDate expenseDate,
        String note
) {
    public static ExpenseResponse from(Expense e) {
        return new ExpenseResponse(e.getId(), e.getTitle(), e.getAmount(), e.getCategory(),
                e.getPaymentMode(), e.getExpenseDate(), e.getNote());
    }
}
