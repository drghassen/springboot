package com.myapps.hub.budget.dto;

import com.myapps.hub.budget.entity.RecurringTransaction.BudgetRecurrenceType;
import com.myapps.hub.budget.entity.Transaction.TransactionCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record RecurringTransactionRequest(
        @NotBlank(message = "Label is required")
        @Size(max = 150, message = "Label must not exceed 150 characters")
        String label,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        BigDecimal amount,

        @NotNull(message = "Category is required")
        TransactionCategory category,

        @NotNull(message = "Recurrence type is required")
        BudgetRecurrenceType recurrenceType,

        @NotNull(message = "Next run date is required")
        Instant nextRunDate,

        Boolean active
) {
}
