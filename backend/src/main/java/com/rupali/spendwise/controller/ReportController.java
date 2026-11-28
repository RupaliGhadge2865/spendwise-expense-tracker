package com.rupali.spendwise.controller;

import com.rupali.spendwise.dto.BudgetRequest;
import com.rupali.spendwise.dto.BudgetResponse;
import com.rupali.spendwise.dto.MonthlySummaryResponse;
import com.rupali.spendwise.service.BudgetService;
import com.rupali.spendwise.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/api")
@Tag(name = "Reports & Budgets")
public class ReportController {

    private final ReportService reportService;
    private final BudgetService budgetService;

    public ReportController(ReportService reportService, BudgetService budgetService) {
        this.reportService = reportService;
        this.budgetService = budgetService;
    }

    @GetMapping("/reports/monthly/{month}")
    @Operation(summary = "Monthly summary, e.g. /api/reports/monthly/2026-11")
    public MonthlySummaryResponse monthlySummary(@PathVariable YearMonth month) {
        return reportService.monthlySummary(month);
    }

    @PutMapping("/budgets/{month}")
    @Operation(summary = "Set or update the spending limit for a month, e.g. /api/budgets/2026-11")
    public BudgetResponse setBudget(@PathVariable YearMonth month, @Valid @RequestBody BudgetRequest request) {
        return budgetService.setBudget(month, request.limitAmount());
    }
}
