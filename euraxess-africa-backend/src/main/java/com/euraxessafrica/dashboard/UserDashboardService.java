package com.euraxessafrica.dashboard;

import com.euraxessafrica.dashboard.dto.UserDashboardResponse;
import com.euraxessafrica.dashboard.internal.UserDashboardApplicationService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserDashboardService {

    private final UserDashboardApplicationService delegate;

    public UserDashboardService(
            UserDashboardApplicationService delegate
    ) {
        this.delegate = delegate;
    }

    public UserDashboardResponse getDashboard(
            UUID userId,
            int top,
            int recent
    ) {
        return delegate.getDashboard(userId, top, recent);
    }
}
