package com.rupali.spendwise.dto;

import java.math.BigDecimal;

public record BudgetResponse(String month, BigDecimal limitAmount) {
}
