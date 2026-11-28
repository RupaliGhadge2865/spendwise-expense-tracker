package com.rupali.spendwise.service;

import com.rupali.spendwise.dto.ExpenseRequest;
import com.rupali.spendwise.dto.ExpenseResponse;
import com.rupali.spendwise.dto.PageResponse;
import com.rupali.spendwise.entity.Category;
import com.rupali.spendwise.entity.Expense;
import com.rupali.spendwise.exception.BadRequestException;
import com.rupali.spendwise.exception.ResourceNotFoundException;
import com.rupali.spendwise.repository.ExpenseRepository;
import com.rupali.spendwise.repository.ExpenseSpecifications;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Transactional
    public ExpenseResponse create(ExpenseRequest request) {
        Expense expense = new Expense();
        apply(request, expense);
        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    @Transactional
    public ExpenseResponse update(Long id, ExpenseRequest request) {
        Expense expense = find(id);
        apply(request, expense);
        return ExpenseResponse.from(expense);
    }

    @Transactional
    public void delete(Long id) {
        expenseRepository.delete(find(id));
    }

    @Transactional(readOnly = true)
    public ExpenseResponse get(Long id) {
        return ExpenseResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ExpenseResponse> search(LocalDate from, LocalDate to, Category category, String keyword,
                                                Pageable pageable) {
        validateRange(from, to);
        return PageResponse.from(expenseRepository
                .findAll(ExpenseSpecifications.withFilters(from, to, category, keyword), pageable)
                .map(ExpenseResponse::from));
    }

    /** Builds a CSV file (opens in Excel) of all expenses in the date range. */
    @Transactional(readOnly = true)
    public String exportCsv(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new BadRequestException("Both 'from' and 'to' dates are required for export");
        }
        validateRange(from, to);
        List<Expense> expenses = expenseRepository.findByExpenseDateBetweenOrderByExpenseDateAsc(from, to);

        StringBuilder csv = new StringBuilder("Date,Title,Category,Payment Mode,Amount,Note\n");
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        for (Expense e : expenses) {
            csv.append(e.getExpenseDate().format(fmt)).append(',')
                    .append(escape(e.getTitle())).append(',')
                    .append(e.getCategory()).append(',')
                    .append(e.getPaymentMode()).append(',')
                    .append(e.getAmount().toPlainString()).append(',')
                    .append(escape(e.getNote())).append('\n');
        }
        return csv.toString();
    }

    private Expense find(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id " + id));
    }

    private void apply(ExpenseRequest request, Expense expense) {
        expense.setTitle(request.title().trim());
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setPaymentMode(request.paymentMode());
        expense.setExpenseDate(request.expenseDate());
        expense.setNote(request.note() == null || request.note().isBlank() ? null : request.note().trim());
    }

    private static void validateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("'from' date must be on or before 'to' date");
        }
    }

    /** CSV rule: wrap in quotes if the value has a comma, quote or newline; double any quotes inside. */
    static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
