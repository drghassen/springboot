package com.myapps.hub.tasks.controller;

import com.myapps.hub.shared.dto.ApiResponse;
import com.myapps.hub.tasks.dto.TaskRequest;
import com.myapps.hub.tasks.dto.TaskResponse;
import com.myapps.hub.tasks.dto.TaskStatsDto;
import com.myapps.hub.tasks.entity.Task.TaskPriority;
import com.myapps.hub.tasks.entity.Task.TaskStatus;
import com.myapps.hub.tasks.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public ApiResponse<Page<TaskResponse>> findAll(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) Instant dueFrom,
            @RequestParam(required = false) Instant dueTo,
            @RequestParam(required = false) Boolean overdue,
            Pageable pageable
    ) {
        return ApiResponse.success(taskService.findAllForUser(userId, q, status, priority, dueFrom, dueTo, overdue, pageable));
    }

    @GetMapping("/stats")
    public ApiResponse<TaskStatsDto> getStats(@RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success(taskService.getStats(userId));
    }

    @GetMapping("/{id}")
    public ApiResponse<TaskResponse> findById(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return ApiResponse.success(taskService.findByIdForUser(userId, id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody TaskRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created or returned if already existing", taskService.create(userId, request)));
    }

    @PutMapping("/{id}")
    public ApiResponse<TaskResponse> update(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request
    ) {
        return ApiResponse.success("Task updated", taskService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        taskService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }
}
