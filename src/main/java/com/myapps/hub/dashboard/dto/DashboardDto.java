package com.myapps.hub.dashboard.dto;

import com.myapps.hub.user.dto.UserResponse;
import com.myapps.hub.notes.dto.NoteResponse;
import com.myapps.hub.tasks.dto.TaskResponse;
import com.myapps.hub.budget.entity.Transaction.TransactionCategory;

import java.math.BigDecimal;
import java.util.List;

public record DashboardDto(
        UserResponse user,
        long notesCount,
        long openTasksCount,
        long overdueTasksCount,
        BigDecimal budgetBalance,
        BigDecimal monthExpenses,
        BigDecimal monthlyBalance,
        TransactionCategory topExpenseCategory,
        List<NoteResponse> recentNotes,
        List<TaskResponse> overdueTasks,
        List<TaskResponse> upcomingTasks
) {
}
