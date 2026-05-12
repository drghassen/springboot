package com.myapps.hub.tasks.mapper;

import com.myapps.hub.tasks.dto.TaskRequest;
import com.myapps.hub.tasks.dto.TaskResponse;
import com.myapps.hub.tasks.entity.Task;
import com.myapps.hub.user.entity.User;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-12T01:56:49+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Ubuntu)"
)
@Component
public class TaskMapperImpl implements TaskMapper {

    @Override
    public Task toEntity(TaskResponse dto) {
        if ( dto == null ) {
            return null;
        }

        Task task = new Task();

        task.setId( dto.id() );
        task.setTitle( dto.title() );
        task.setDescription( dto.description() );
        task.setStatus( dto.status() );
        task.setPriority( dto.priority() );
        task.setDueDate( dto.dueDate() );
        task.setReminderAt( dto.reminderAt() );
        task.setRecurrenceType( dto.recurrenceType() );
        task.setRecurrenceInterval( dto.recurrenceInterval() );
        task.setCreatedAt( dto.createdAt() );
        task.setUpdatedAt( dto.updatedAt() );

        return task;
    }

    @Override
    public List<TaskResponse> toDtoList(List<Task> entities) {
        if ( entities == null ) {
            return null;
        }

        List<TaskResponse> list = new ArrayList<TaskResponse>( entities.size() );
        for ( Task task : entities ) {
            list.add( toDto( task ) );
        }

        return list;
    }

    @Override
    public Task toEntity(TaskRequest request) {
        if ( request == null ) {
            return null;
        }

        Task task = new Task();

        task.setTitle( request.title() );
        task.setDescription( request.description() );
        task.setStatus( request.status() );
        task.setPriority( request.priority() );
        task.setDueDate( request.dueDate() );
        task.setReminderAt( request.reminderAt() );
        task.setRecurrenceType( request.recurrenceType() );
        task.setRecurrenceInterval( request.recurrenceInterval() );

        return task;
    }

    @Override
    public TaskResponse toDto(Task task) {
        if ( task == null ) {
            return null;
        }

        Long userId = null;
        Long parentTaskId = null;
        Long id = null;
        String title = null;
        String description = null;
        Task.TaskStatus status = null;
        Task.TaskPriority priority = null;
        Instant dueDate = null;
        Instant reminderAt = null;
        Task.RecurrenceType recurrenceType = null;
        Integer recurrenceInterval = null;
        Instant createdAt = null;
        Instant updatedAt = null;

        userId = taskUserId( task );
        parentTaskId = taskParentTaskId( task );
        id = task.getId();
        title = task.getTitle();
        description = task.getDescription();
        status = task.getStatus();
        priority = task.getPriority();
        dueDate = task.getDueDate();
        reminderAt = task.getReminderAt();
        recurrenceType = task.getRecurrenceType();
        recurrenceInterval = task.getRecurrenceInterval();
        createdAt = task.getCreatedAt();
        updatedAt = task.getUpdatedAt();

        TaskResponse taskResponse = new TaskResponse( id, userId, title, description, status, priority, dueDate, reminderAt, recurrenceType, recurrenceInterval, parentTaskId, createdAt, updatedAt );

        return taskResponse;
    }

    @Override
    public void updateEntity(TaskRequest request, Task task) {
        if ( request == null ) {
            return;
        }

        task.setTitle( request.title() );
        task.setDescription( request.description() );
        task.setStatus( request.status() );
        task.setPriority( request.priority() );
        task.setDueDate( request.dueDate() );
        task.setReminderAt( request.reminderAt() );
        task.setRecurrenceType( request.recurrenceType() );
        task.setRecurrenceInterval( request.recurrenceInterval() );
    }

    private Long taskUserId(Task task) {
        User user = task.getUser();
        if ( user == null ) {
            return null;
        }
        return user.getId();
    }

    private Long taskParentTaskId(Task task) {
        Task parentTask = task.getParentTask();
        if ( parentTask == null ) {
            return null;
        }
        return parentTask.getId();
    }
}
