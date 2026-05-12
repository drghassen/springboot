package com.myapps.hub.tasks.repository;

import com.myapps.hub.tasks.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

    Page<Task> findByUserId(Long userId, Pageable pageable);

    long countByUserIdAndStatusNot(Long userId, Task.TaskStatus status);

    long countByUserIdAndStatusNotAndDueDateBefore(Long userId, Task.TaskStatus status, Instant dueDate);

    long countByUserIdAndStatusAndUpdatedAtBetween(Long userId, Task.TaskStatus status, Instant from, Instant to);

    List<Task> findTop5ByUserIdAndStatusNotAndDueDateBeforeOrderByDueDateAsc(Long userId, Task.TaskStatus status, Instant dueDate);

    List<Task> findTop5ByUserIdAndStatusNotAndDueDateAfterOrderByDueDateAsc(Long userId, Task.TaskStatus status, Instant dueDate);

    Optional<Task> findByIdAndUserId(Long id, Long userId);

    Optional<Task> findFirstByUserIdAndTitleIgnoreCaseAndDueDate(Long userId, String title, Instant dueDate);
}
