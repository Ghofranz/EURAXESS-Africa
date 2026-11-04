package com.euraxessafrica.dashboard;

import com.euraxessafrica.dashboard.dto.DashboardResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse dashboard(
            @RequestParam(defaultValue = "12") int months,
            @RequestParam(defaultValue = "10") int top,
            @RequestParam(defaultValue = "5") int recent
    ) {
        int safeMonths = clamp(months, 1, 36);
        int safeTop = clamp(top, 1, 50);
        int safeRecent = clamp(recent, 1, 50);

        return dashboardService.getDashboard(
                safeMonths,
                safeTop,
                safeRecent
        );
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
