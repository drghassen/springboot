package com.myapps.hub.budget.dto;

import com.myapps.hub.budget.entity.Transaction.TransactionCategory;

import java.math.BigDecimal;
import java.util.Map;

public record BudgetSummaryDto(
        Long userId,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal balance,
        Map<TransactionCategory, BigDecimal> totalsByCategory
) {
}
