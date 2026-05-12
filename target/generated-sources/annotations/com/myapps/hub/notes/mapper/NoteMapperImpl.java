package com.myapps.hub.notes.mapper;

import com.myapps.hub.notes.dto.NoteRequest;
import com.myapps.hub.notes.dto.NoteResponse;
import com.myapps.hub.notes.entity.Note;
import com.myapps.hub.user.entity.User;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-12T01:56:48+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Ubuntu)"
)
@Component
public class NoteMapperImpl implements NoteMapper {

    @Override
    public Note toEntity(NoteResponse dto) {
        if ( dto == null ) {
            return null;
        }

        Note note = new Note();

        note.setId( dto.id() );
        note.setTitle( dto.title() );
        note.setContent( dto.content() );
        Set<Note.NoteTag> set = dto.tags();
        if ( set != null ) {
            note.setTags( new LinkedHashSet<Note.NoteTag>( set ) );
        }
        note.setFavorite( dto.favorite() );
        note.setArchived( dto.archived() );
        note.setCreatedAt( dto.createdAt() );
        note.setUpdatedAt( dto.updatedAt() );

        return note;
    }

    @Override
    public List<NoteResponse> toDtoList(List<Note> entities) {
        if ( entities == null ) {
            return null;
        }

        List<NoteResponse> list = new ArrayList<NoteResponse>( entities.size() );
        for ( Note note : entities ) {
            list.add( toDto( note ) );
        }

        return list;
    }

    @Override
    public Note toEntity(NoteRequest request) {
        if ( request == null ) {
            return null;
        }

        Note note = new Note();

        note.setTitle( request.title() );
        note.setContent( request.content() );
        Set<Note.NoteTag> set = request.tags();
        if ( set != null ) {
            note.setTags( new LinkedHashSet<Note.NoteTag>( set ) );
        }

        note.setFavorite( Boolean.TRUE.equals(request.favorite()) );
        note.setArchived( Boolean.TRUE.equals(request.archived()) );

        return note;
    }

    @Override
    public NoteResponse toDto(Note note) {
        if ( note == null ) {
            return null;
        }

        Long userId = null;
        Long id = null;
        String title = null;
        String content = null;
        Set<Note.NoteTag> tags = null;
        boolean favorite = false;
        boolean archived = false;
        Instant createdAt = null;
        Instant updatedAt = null;

        userId = noteUserId( note );
        id = note.getId();
        title = note.getTitle();
        content = note.getContent();
        Set<Note.NoteTag> set = note.getTags();
        if ( set != null ) {
            tags = new LinkedHashSet<Note.NoteTag>( set );
        }
        favorite = note.isFavorite();
        archived = note.isArchived();
        createdAt = note.getCreatedAt();
        updatedAt = note.getUpdatedAt();

        NoteResponse noteResponse = new NoteResponse( id, userId, title, content, tags, favorite, archived, createdAt, updatedAt );

        return noteResponse;
    }

    @Override
    public void updateEntity(NoteRequest request, Note note) {
        if ( request == null ) {
            return;
        }

        note.setTitle( request.title() );
        note.setContent( request.content() );
        if ( note.getTags() != null ) {
            Set<Note.NoteTag> set = request.tags();
            if ( set != null ) {
                note.getTags().clear();
                note.getTags().addAll( set );
            }
            else {
                note.setTags( null );
            }
        }
        else {
            Set<Note.NoteTag> set = request.tags();
            if ( set != null ) {
                note.setTags( new LinkedHashSet<Note.NoteTag>( set ) );
            }
        }
        if ( request.favorite() != null ) {
            note.setFavorite( request.favorite() );
        }
        if ( request.archived() != null ) {
            note.setArchived( request.archived() );
        }
    }

    private Long noteUserId(Note note) {
        User user = note.getUser();
        if ( user == null ) {
            return null;
        }
        return user.getId();
    }
}
