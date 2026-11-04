package com.euraxessafrica.export.dto;

import com.euraxessafrica.export.SortDirection;
import com.euraxessafrica.export.TagMatchMode;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ExportContactsRequest(
        @Size(max = 200) String q,

        @Size(max = 320) String emailAddress,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Size(max = 120) String countryOfOrigin,
        @Size(max = 150) String city,
        @Size(max = 50) String phoneNumber,
        @Size(max = 255) String affiliation,
        @Size(max = 150) String function,
        @Size(max = 255) String experience,
        @Size(max = 255) String facultyDepartment,
        @Size(max = 150) String researchCareerStage,

        Set<@Size(max = 100) String> tags,
        TagMatchMode tagMatchMode,

        String sortBy,
        SortDirection sortDirection
) {
    public TagMatchMode resolvedTagMatchMode() {
        return tagMatchMode == null ? TagMatchMode.ANY : tagMatchMode;
    }

    public SortDirection resolvedSortDirection() {
        return sortDirection == null ? SortDirection.ASC : sortDirection;
    }

    public String resolvedSortBy() {
        return sortBy == null || sortBy.isBlank()
                ? "lastName"
                : sortBy.trim();
    }
}
