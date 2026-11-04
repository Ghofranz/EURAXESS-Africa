package com.euraxessafrica.dashboard.dto;

import java.time.Instant;
import java.util.List;

public record UserDashboardResponse(
        Instant generatedAt,
        UserDashboardOverviewResponse overview,
        List<LabelCountResponse> countryDistribution,
        List<LabelCountResponse> topTags,
        List<LabelCountResponse> researchCareerStages,
        List<RecentContactResponse> recentContacts,
        List<UserRecentExportResponse> myRecentExports
) {
}
