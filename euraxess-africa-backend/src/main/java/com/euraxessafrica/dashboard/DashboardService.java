package com.euraxessafrica.dashboard;

import com.euraxessafrica.dashboard.dto.DashboardResponse;
import com.euraxessafrica.dashboard.internal.DashboardApplicationService;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final DashboardApplicationService delegate;

    public DashboardService(DashboardApplicationService delegate) {
        this.delegate = delegate;
    }

    public DashboardResponse getDashboard(
            int months,
            int top,
            int recent
    ) {
        return delegate.getDashboard(months, top, recent);
    }
}
