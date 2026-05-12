package com.myapps.hub.notes.dto;

import java.time.Instant;

public record NoteHistoryResponse(
        Long id,
        Long noteId,
        Long userId,
        String action,
        String title,
        String content,
        String tags,
        boolean favorite,
        boolean archived,
        Instant changedAt
) {
}
