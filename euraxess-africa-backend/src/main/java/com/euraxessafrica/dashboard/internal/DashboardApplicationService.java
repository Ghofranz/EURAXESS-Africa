package com.euraxessafrica.dashboard.internal;

import com.euraxessafrica.dashboard.dto.DashboardResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class DashboardApplicationService {

    private final DashboardQueryRepository repository;

    DashboardApplicationService(DashboardQueryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(
            int months,
            int top,
            int recent
    ) {
        return new DashboardResponse(
                Instant.now(),
                repository.overview(),
                repository.contactEvolution(months),
                repository.countryDistribution(),
                repository.topTags(top),
                repository.topAffiliations(top),
                repository.researchCareerStages(),
                repository.recentContacts(recent)
        );
    }
}
