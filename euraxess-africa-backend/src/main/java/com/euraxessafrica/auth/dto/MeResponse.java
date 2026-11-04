package com.euraxessafrica.auth.dto;

import com.euraxessafrica.auth.Role;

import java.util.UUID;

public record MeResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        Role role
) {
}
