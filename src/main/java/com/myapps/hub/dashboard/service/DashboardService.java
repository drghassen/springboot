package com.myapps.hub.dashboard.service;

import com.myapps.hub.budget.dto.BudgetSummaryDto;
import com.myapps.hub.budget.entity.Transaction;
import com.myapps.hub.budget.entity.Transaction.TransactionCategory;
import com.myapps.hub.budget.repository.TransactionRepository;
import com.myapps.hub.budget.service.BudgetService;
import com.myapps.hub.dashboard.dto.DashboardDto;
import com.myapps.hub.notes.mapper.NoteMapper;
import com.myapps.hub.notes.repository.NoteRepository;
import com.myapps.hub.tasks.entity.Task.TaskStatus;
import com.myapps.hub.tasks.mapper.TaskMapper;
import com.myapps.hub.tasks.repository.TaskRepository;
import com.myapps.hub.user.dto.UserResponse;
import com.myapps.hub.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserService userService;
    private final NoteRepository noteRepository;
    private final TaskRepository taskRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetService budgetService;
    private final NoteMapper noteMapper;
    private final TaskMapper taskMapper;

    @Transactional(readOnly = true)
    public DashboardDto getDashboard(Long userId) {
        UserResponse user = userService.findById(userId);
        BudgetSummaryDto budgetSummary = budgetService.getSummary(userId);
        Instant now = Instant.now();
        YearMonth currentMonth = YearMonth.now(ZoneOffset.UTC);
        Instant monthStart = currentMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant monthEnd = currentMonth.plusMonths(1).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusMillis(1);
        Map<TransactionCategory, BigDecimal> expensesByCategory = new EnumMap<>(TransactionCategory.class);
        BigDecimal monthIncome = BigDecimal.ZERO;
        BigDecimal monthExpenses = BigDecimal.ZERO;
        for (Transaction transaction : transactionRepository.findByUserIdAndTransactionDateBetween(userId, monthStart, monthEnd)) {
            if (transaction.getCategory() == TransactionCategory.INCOME) {
                monthIncome = monthIncome.add(transaction.getAmount());
            } else {
                monthExpenses = monthExpenses.add(transaction.getAmount());
                expensesByCategory.merge(transaction.getCategory(), transaction.getAmount(), BigDecimal::add);
            }
        }
        TransactionCategory topExpenseCategory = expensesByCategory.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        return new DashboardDto(
                user,
                noteRepository.countByUserId(userId),
                taskRepository.countByUserIdAndStatusNot(userId, TaskStatus.DONE),
                taskRepository.countByUserIdAndStatusNotAndDueDateBefore(userId, TaskStatus.DONE, now),
                budgetSummary.balance(),
                monthExpenses,
                monthIncome.subtract(monthExpenses),
                topExpenseCategory,
                noteRepository.findTop5ByUserIdAndArchivedFalseOrderByUpdatedAtDesc(userId).stream().map(noteMapper::toDto).toList(),
                taskRepository.findTop5ByUserIdAndStatusNotAndDueDateBeforeOrderByDueDateAsc(userId, TaskStatus.DONE, now).stream().map(taskMapper::toDto).toList(),
                taskRepository.findTop5ByUserIdAndStatusNotAndDueDateAfterOrderByDueDateAsc(userId, TaskStatus.DONE, now).stream().map(taskMapper::toDto).toList()
        );
    }
}
