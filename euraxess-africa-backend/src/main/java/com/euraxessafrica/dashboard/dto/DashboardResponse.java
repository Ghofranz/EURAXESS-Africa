package com.euraxessafrica.dashboard.dto;

import java.time.Instant;
import java.util.List;

public record DashboardResponse(
        Instant generatedAt,
        DashboardOverviewResponse overview,
        List<MonthlyContactResponse> contactEvolution,
        List<LabelCountResponse> countryDistribution,
        List<LabelCountResponse> topTags,
        List<LabelCountResponse> topAffiliations,
        List<LabelCountResponse> researchCareerStages,
        List<RecentContactResponse> recentContacts
) {
}
