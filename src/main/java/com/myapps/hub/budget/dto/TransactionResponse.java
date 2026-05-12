package com.myapps.hub.budget.dto;

import com.myapps.hub.budget.entity.Transaction.TransactionCategory;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        Long userId,
        String label,
        BigDecimal amount,
        TransactionCategory category,
        Instant transactionDate,
        Instant createdAt
) {
}
