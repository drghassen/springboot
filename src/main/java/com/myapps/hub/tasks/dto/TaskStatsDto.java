package com.myapps.hub.tasks.dto;

public record TaskStatsDto(
        Long userId,
        long openTasks,
        long overdueTasks,
        long completedThisWeek
) {
}
