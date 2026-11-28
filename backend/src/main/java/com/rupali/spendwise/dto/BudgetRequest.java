package com.rupali.spendwise.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BudgetRequest(
        @NotNull(message = "Limit amount is required")
        @DecimalMin(value = "1.00", message = "Budget must be at least 1")
        @Digits(integer = 10, fraction = 2)
        BigDecimal limitAmount
) {
}
