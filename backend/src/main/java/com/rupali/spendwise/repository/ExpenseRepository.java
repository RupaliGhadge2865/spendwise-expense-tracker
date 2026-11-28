package com.rupali.spendwise.repository;

import com.rupali.spendwise.dto.CategoryTotal;
import com.rupali.spendwise.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long>, JpaSpecificationExecutor<Expense> {

    /** Total spent and number of expenses per category in a date range, highest first. */
    @Query("""
            SELECT new com.rupali.spendwise.dto.CategoryTotal(e.category, SUM(e.amount), COUNT(e))
            FROM Expense e
            WHERE e.expenseDate BETWEEN :from AND :to
            GROUP BY e.category
            ORDER BY SUM(e.amount) DESC
            """)
    List<CategoryTotal> sumByCategory(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Returns null when there are no expenses in the range (SQL SUM of no rows is NULL). */
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.expenseDate BETWEEN :from AND :to")
    BigDecimal sumBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    long countByExpenseDateBetween(LocalDate from, LocalDate to);

    List<Expense> findByExpenseDateBetweenOrderByExpenseDateAsc(LocalDate from, LocalDate to);
}
