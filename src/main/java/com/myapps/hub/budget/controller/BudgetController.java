package com.myapps.hub.budget.controller;

import com.myapps.hub.budget.dto.BudgetComparisonDto;
import com.myapps.hub.budget.dto.BudgetSummaryDto;
import com.myapps.hub.budget.dto.MonthlyBudgetRequest;
import com.myapps.hub.budget.dto.MonthlyBudgetResponse;
import com.myapps.hub.budget.dto.RecurringTransactionRequest;
import com.myapps.hub.budget.dto.RecurringTransactionResponse;
import com.myapps.hub.budget.dto.TransactionRequest;
import com.myapps.hub.budget.dto.TransactionResponse;
import com.myapps.hub.budget.entity.Transaction.TransactionCategory;
import com.myapps.hub.budget.service.BudgetService;
import com.myapps.hub.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping("/transactions")
    public ApiResponse<Page<TransactionResponse>> findAllTransactions(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TransactionCategory category,
            @RequestParam(required = false) Instant dateFrom,
            @RequestParam(required = false) Instant dateTo,
            Pageable pageable
    ) {
        return ApiResponse.success(budgetService.findAllForUser(userId, q, category, dateFrom, dateTo, pageable));
    }

    @GetMapping("/transactions/{id}")
    public ApiResponse<TransactionResponse> findTransactionById(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return ApiResponse.success(budgetService.findByIdForUser(userId, id));
    }

    @GetMapping("/summary")
    public ApiResponse<BudgetSummaryDto> getSummary(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) TransactionCategory category,
            @RequestParam(required = false) Instant dateFrom,
            @RequestParam(required = false) Instant dateTo
    ) {
        return ApiResponse.success(budgetService.getSummary(userId, category, dateFrom, dateTo));
    }

    @GetMapping("/monthly-budgets")
    public ApiResponse<List<MonthlyBudgetResponse>> findMonthlyBudgets(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam String month
    ) {
        return ApiResponse.success(budgetService.findMonthlyBudgets(userId, month));
    }

    @PostMapping("/monthly-budgets")
    public ResponseEntity<ApiResponse<MonthlyBudgetResponse>> upsertMonthlyBudget(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody MonthlyBudgetRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Monthly budget created or updated", budgetService.upsertMonthlyBudget(userId, request)));
    }

    @GetMapping("/monthly-budgets/comparison")
    public ApiResponse<List<BudgetComparisonDto>> compareMonthlyBudget(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam String month
    ) {
        return ApiResponse.success(budgetService.compareMonthlyBudget(userId, month));
    }

    @GetMapping("/recurring-transactions")
    public ApiResponse<List<RecurringTransactionResponse>> findRecurringTransactions(@RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success(budgetService.findRecurringTransactions(userId));
    }

    @PostMapping("/recurring-transactions")
    public ResponseEntity<ApiResponse<RecurringTransactionResponse>> createRecurringTransaction(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody RecurringTransactionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Recurring transaction created", budgetService.createRecurringTransaction(userId, request)));
    }

    @GetMapping(value = "/transactions/export.csv", produces = "text/csv")
    public ResponseEntity<String> exportTransactionsCsv(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) TransactionCategory category,
            @RequestParam(required = false) Instant dateFrom,
            @RequestParam(required = false) Instant dateTo
    ) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.csv")
                .contentType(new MediaType("text", "csv"))
                .body(budgetService.exportTransactionsCsv(userId, category, dateFrom, dateTo));
    }

    @PostMapping("/transactions")
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody TransactionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transaction created or returned if already existing", budgetService.create(userId, request)));
    }

    @PutMapping("/transactions/{id}")
    public ApiResponse<TransactionResponse> updateTransaction(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequest request
    ) {
        return ApiResponse.success("Transaction updated", budgetService.update(userId, id, request));
    }

    @DeleteMapping("/transactions/{id}")
    public ResponseEntity<Void> deleteTransaction(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        budgetService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }
}
