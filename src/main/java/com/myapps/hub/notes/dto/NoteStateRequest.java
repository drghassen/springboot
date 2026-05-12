package com.myapps.hub.notes.dto;

import jakarta.validation.constraints.NotNull;

public record NoteStateRequest(
        @NotNull(message = "Enabled flag is required")
        Boolean enabled
) {
}
