package com.myapps.hub.notes.dto;

import com.myapps.hub.notes.entity.Note.NoteTag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record NoteRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @NotBlank(message = "Content is required")
        @Size(max = 5000, message = "Content must not exceed 5000 characters")
        String content,

        Set<NoteTag> tags,

        Boolean favorite,

        Boolean archived
) {
}
