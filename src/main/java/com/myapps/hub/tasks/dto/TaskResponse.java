package com.myapps.hub.tasks.dto;

import com.myapps.hub.tasks.entity.Task.RecurrenceType;
import com.myapps.hub.tasks.entity.Task.TaskPriority;
import com.myapps.hub.tasks.entity.Task.TaskStatus;

import java.time.Instant;

public record TaskResponse(
        Long id,
        Long userId,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        Instant dueDate,
        Instant reminderAt,
        RecurrenceType recurrenceType,
        Integer recurrenceInterval,
        Long parentTaskId,
        Instant createdAt,
        Instant updatedAt
) {
}
