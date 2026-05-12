package com.myapps.hub.budget.dto;

import com.myapps.hub.budget.entity.RecurringTransaction.BudgetRecurrenceType;
import com.myapps.hub.budget.entity.Transaction.TransactionCategory;

import java.math.BigDecimal;
import java.time.Instant;

public record RecurringTransactionResponse(
        Long id,
        Long userId,
        String label,
        BigDecimal amount,
        TransactionCategory category,
        BudgetRecurrenceType recurrenceType,
        Instant nextRunDate,
        boolean active
) {
}
