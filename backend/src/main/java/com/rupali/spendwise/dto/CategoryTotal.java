package com.rupali.spendwise.dto;

import com.rupali.spendwise.entity.Category;

import java.math.BigDecimal;

/** One row of the GROUP BY category report (filled directly by a JPQL constructor expression). */
public record CategoryTotal(Category category, BigDecimal total, Long count) {
}
