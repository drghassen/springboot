package com.myapps.hub.notes.dto;

import com.myapps.hub.notes.entity.Note.NoteTag;

import java.time.Instant;
import java.util.Set;

public record NoteResponse(
        Long id,
        Long userId,
        String title,
        String content,
        Set<NoteTag> tags,
        boolean favorite,
        boolean archived,
        Instant createdAt,
        Instant updatedAt
) {
}
