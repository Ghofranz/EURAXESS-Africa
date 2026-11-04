package com.euraxessafrica.search.dto;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record ContactSearchResult(
        UUID id,
        String emailAddress,
        String firstName,
        String lastName,
        String countryOfOrigin,
        String city,
        String phoneNumber,
        String affiliation,
        String function,
        String experience,
        String facultyDepartment,
        String researchCareerStage,
        Set<String> tags,
        Instant createdAt,
        Instant updatedAt
) {
}
