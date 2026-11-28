package com.rupali.spendwise.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Spending limit for one month, stored as "YYYY-MM" (e.g. "2026-11"). */
@Entity
@Table(name = "monthly_budgets")
public class MonthlyBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "budget_month", nullable = false, unique = true, length = 7)
    private String month;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal limitAmount;

    public MonthlyBudget() {
    }

    public MonthlyBudget(String month, BigDecimal limitAmount) {
        this.month = month;
        this.limitAmount = limitAmount;
    }

    public Long getId() { return id; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public BigDecimal getLimitAmount() { return limitAmount; }
    public void setLimitAmount(BigDecimal limitAmount) { this.limitAmount = limitAmount; }
}
