package com.euraxessafrica.dashboard.dto;

public record UserDashboardOverviewResponse(
        long totalContacts,
        long totalCountries,
        long totalTags,
        long myCompletedExports,
        long myExportedRows
) {
}
