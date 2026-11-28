package com.rupali.spendwise.controller;

import com.rupali.spendwise.dto.ExpenseResponse;
import com.rupali.spendwise.entity.Category;
import com.rupali.spendwise.entity.PaymentMode;
import com.rupali.spendwise.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExpenseService expenseService;

    @Test
    void create_withValidBody_returns201() throws Exception {
        when(expenseService.create(any())).thenReturn(new ExpenseResponse(1L, "Groceries", new BigDecimal("2500.00"),
                Category.FOOD, PaymentMode.UPI, LocalDate.of(2026, 11, 3), null));

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Groceries","amount":2500.00,"category":"FOOD",
                                 "paymentMode":"UPI","expenseDate":"2026-11-03"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.category").value("FOOD"));
    }

    @Test
    void create_withNegativeAmountAndNoTitle_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","amount":-5,"category":"FOOD",
                                 "paymentMode":"UPI","expenseDate":"2026-11-03"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.amount").exists());
    }

    @Test
    void create_withUnknownCategory_returns400() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Thing","amount":10,"category":"CRYPTO",
                                 "paymentMode":"UPI","expenseDate":"2026-11-03"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
