package com.euraxessafrica.auth.dto;

import com.euraxessafrica.auth.Role;

import java.time.Instant;
import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Instant expiresAt,
        UUID userId,
        String email,
        String firstName,
        String lastName,
        Role role
) {
}
