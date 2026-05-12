package com.myapps.hub.notes.mapper;

import com.myapps.hub.notes.dto.NoteRequest;
import com.myapps.hub.notes.dto.NoteResponse;
import com.myapps.hub.notes.entity.Note;
import com.myapps.hub.shared.mapper.EntityMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface NoteMapper extends EntityMapper<Note, NoteResponse> {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "favorite", expression = "java(Boolean.TRUE.equals(request.favorite()))")
    @Mapping(target = "archived", expression = "java(Boolean.TRUE.equals(request.archived()))")
    Note toEntity(NoteRequest request);

    @Mapping(target = "userId", source = "user.id")
    NoteResponse toDto(Note note);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(NoteRequest request, @MappingTarget Note note);
}
