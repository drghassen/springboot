package com.myapps.hub.budget.dto;

import com.myapps.hub.budget.entity.Transaction.TransactionCategory;

import java.math.BigDecimal;

public record MonthlyBudgetResponse(
        Long id,
        Long userId,
        TransactionCategory category,
        String month,
        BigDecimal plannedAmount
) {
}
