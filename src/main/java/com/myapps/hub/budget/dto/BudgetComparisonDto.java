package com.myapps.hub.budget.dto;

import com.myapps.hub.budget.entity.Transaction.TransactionCategory;

import java.math.BigDecimal;

public record BudgetComparisonDto(
        TransactionCategory category,
        String month,
        BigDecimal plannedAmount,
        BigDecimal actualAmount,
        BigDecimal remainingAmount
) {
}
