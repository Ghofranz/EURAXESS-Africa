package com.euraxessafrica.dashboard.internal;

import com.euraxessafrica.dashboard.dto.UserDashboardResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class UserDashboardApplicationService {

    private final UserDashboardQueryRepository repository;

    UserDashboardApplicationService(
            UserDashboardQueryRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public UserDashboardResponse getDashboard(
            UUID userId,
            int top,
            int recent
    ) {
        return new UserDashboardResponse(
                Instant.now(),
                repository.overview(userId),
                repository.countryDistribution(top),
                repository.topTags(top),
                repository.researchCareerStages(),
                repository.recentContacts(recent),
                repository.recentExports(userId, recent)
        );
    }
}
