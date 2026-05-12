package com.myapps.hub.tasks.dto;

import com.myapps.hub.tasks.entity.Task.TaskPriority;
import com.myapps.hub.tasks.entity.Task.TaskStatus;
import com.myapps.hub.tasks.entity.Task.RecurrenceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record TaskRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @NotNull(message = "Status is required")
        TaskStatus status,

        @NotNull(message = "Priority is required")
        TaskPriority priority,

        Instant dueDate,

        Instant reminderAt,

        RecurrenceType recurrenceType,

        Integer recurrenceInterval,

        Long parentTaskId
) {
}
