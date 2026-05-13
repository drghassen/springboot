package com.myapps.hub.user.dto;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        boolean active,
        Instant deactivatedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
