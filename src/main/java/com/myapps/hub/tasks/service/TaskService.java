package com.myapps.hub.tasks.service;

import com.myapps.hub.shared.exception.ResourceNotFoundException;
import com.myapps.hub.tasks.dto.TaskRequest;
import com.myapps.hub.tasks.dto.TaskResponse;
import com.myapps.hub.tasks.dto.TaskStatsDto;
import com.myapps.hub.tasks.entity.Task;
import com.myapps.hub.tasks.entity.Task.RecurrenceType;
import com.myapps.hub.tasks.entity.Task.TaskPriority;
import com.myapps.hub.tasks.entity.Task.TaskStatus;
import com.myapps.hub.tasks.mapper.TaskMapper;
import com.myapps.hub.tasks.repository.TaskRepository;
import com.myapps.hub.user.entity.User;
import com.myapps.hub.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;
    private final TaskMapper taskMapper;

    @Transactional(readOnly = true)
    public Page<TaskResponse> findAllForUser(
            Long userId,
            String query,
            TaskStatus status,
            TaskPriority priority,
            Instant dueFrom,
            Instant dueTo,
            Boolean overdue,
            Pageable pageable
    ) {
        userService.getUserOrThrow(userId);
        return taskRepository.findAll(taskFilters(userId, query, status, priority, dueFrom, dueTo, overdue), pageable).map(taskMapper::toDto);
    }

    @Transactional(readOnly = true)
    public TaskResponse findByIdForUser(Long userId, Long id) {
        return taskMapper.toDto(getTaskOrThrow(userId, id));
    }

    @Transactional
    public TaskResponse create(Long userId, TaskRequest request) {
        return taskRepository.findFirstByUserIdAndTitleIgnoreCaseAndDueDate(userId, request.title(), request.dueDate())
                .map(taskMapper::toDto)
                .orElseGet(() -> {
                    User user = userService.getUserOrThrow(userId);
                    Task task = taskMapper.toEntity(request);
                    task.setUser(user);
                    applyTaskRelationsAndDefaults(userId, request, task);
                    return taskMapper.toDto(taskRepository.save(task));
                });
    }

    @Transactional
    public TaskResponse update(Long userId, Long id, TaskRequest request) {
        Task task = getTaskOrThrow(userId, id);
        taskMapper.updateEntity(request, task);
        applyTaskRelationsAndDefaults(userId, request, task);
        return taskMapper.toDto(task);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Task task = getTaskOrThrow(userId, id);
        taskRepository.delete(task);
    }

    @Transactional(readOnly = true)
    public TaskStatsDto getStats(Long userId) {
        userService.getUserOrThrow(userId);
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Instant weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1L).atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant weekEnd = weekStart.plusSeconds(7 * 24 * 60 * 60L);
        return new TaskStatsDto(
                userId,
                taskRepository.countByUserIdAndStatusNot(userId, TaskStatus.DONE),
                taskRepository.countByUserIdAndStatusNotAndDueDateBefore(userId, TaskStatus.DONE, now),
                taskRepository.countByUserIdAndStatusAndUpdatedAtBetween(userId, TaskStatus.DONE, weekStart, weekEnd)
        );
    }

    private Task getTaskOrThrow(Long userId, Long id) {
        return taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    private Specification<Task> taskFilters(
            Long userId,
            String query,
            TaskStatus status,
            TaskPriority priority,
            Instant dueFrom,
            Instant dueTo,
            Boolean overdue
    ) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            var predicate = criteriaBuilder.equal(root.get("user").get("id"), userId);
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.toLowerCase(Locale.ROOT).trim() + "%";
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.or(
                                criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern),
                                criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), pattern)
                        )
                );
            }
            if (status != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("priority"), priority));
            }
            if (dueFrom != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.greaterThanOrEqualTo(root.get("dueDate"), dueFrom));
            }
            if (dueTo != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.lessThanOrEqualTo(root.get("dueDate"), dueTo));
            }
            if (Boolean.TRUE.equals(overdue)) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.notEqual(root.get("status"), TaskStatus.DONE),
                        criteriaBuilder.lessThan(root.get("dueDate"), Instant.now())
                );
            }
            return predicate;
        };
    }

    private void applyTaskRelationsAndDefaults(Long userId, TaskRequest request, Task task) {
        if (request.parentTaskId() != null) {
            task.setParentTask(getTaskOrThrow(userId, request.parentTaskId()));
        } else {
            task.setParentTask(null);
        }
        if (task.getRecurrenceType() == null) {
            task.setRecurrenceType(RecurrenceType.NONE);
        }
        if (task.getRecurrenceType() == RecurrenceType.NONE) {
            task.setRecurrenceInterval(null);
        } else if (task.getRecurrenceInterval() == null || task.getRecurrenceInterval() < 1) {
            task.setRecurrenceInterval(1);
        }
    }
}
