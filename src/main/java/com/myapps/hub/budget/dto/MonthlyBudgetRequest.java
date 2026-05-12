package com.myapps.hub.budget.dto;

import com.myapps.hub.budget.entity.Transaction.TransactionCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record MonthlyBudgetRequest(
        @NotNull(message = "Category is required")
        TransactionCategory category,

        @NotBlank(message = "Month is required")
        @Pattern(regexp = "\\d{4}-\\d{2}", message = "Month must use YYYY-MM format")
        String month,

        @NotNull(message = "Planned amount is required")
        @DecimalMin(value = "0.01", message = "Planned amount must be greater than 0")
        BigDecimal plannedAmount
) {
}
