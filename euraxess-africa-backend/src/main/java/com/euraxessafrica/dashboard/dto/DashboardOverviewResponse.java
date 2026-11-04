package com.euraxessafrica.dashboard.dto;

public record DashboardOverviewResponse(
        long totalContacts,
        long totalCountries,
        long totalCities,
        long totalAffiliations,
        long totalTags
) {
}
