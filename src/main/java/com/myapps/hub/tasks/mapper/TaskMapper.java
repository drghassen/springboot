package com.myapps.hub.tasks.mapper;

import com.myapps.hub.shared.mapper.EntityMapper;
import com.myapps.hub.tasks.dto.TaskRequest;
import com.myapps.hub.tasks.dto.TaskResponse;
import com.myapps.hub.tasks.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TaskMapper extends EntityMapper<Task, TaskResponse> {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "parentTask", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Task toEntity(TaskRequest request);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "parentTaskId", source = "parentTask.id")
    TaskResponse toDto(Task task);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "parentTask", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(TaskRequest request, @MappingTarget Task task);
}
