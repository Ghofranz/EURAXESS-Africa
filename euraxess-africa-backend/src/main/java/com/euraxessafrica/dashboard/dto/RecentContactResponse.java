package com.euraxessafrica.dashboard.dto;

import java.time.Instant;
import java.util.UUID;

public record RecentContactResponse(
        UUID id,
        String firstName,
        String lastName,
        String emailAddress,
        String countryOfOrigin,
        String city,
        String affiliation,
        String researchCareerStage,
        Instant createdAt
) {
}
