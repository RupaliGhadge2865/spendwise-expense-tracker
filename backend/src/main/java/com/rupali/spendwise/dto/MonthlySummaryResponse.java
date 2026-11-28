package com.rupali.spendwise.dto;

import java.math.BigDecimal;
import java.util.List;

public record MonthlySummaryResponse(
        String month,
        BigDecimal totalSpent,
        long transactionCount,
        BigDecimal budget,             // null when no budget is set
        BigDecimal remaining,          // null when no budget is set
        BigDecimal percentUsed,        // null when no budget is set
        boolean overBudget,
        BigDecimal previousMonthSpent,
        BigDecimal changeFromPreviousPercent, // null when last month had no spending
        List<CategoryTotal> byCategory
) {
}
