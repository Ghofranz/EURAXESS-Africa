package com.euraxessafrica.dashboard;

import com.euraxessafrica.dashboard.dto.UserDashboardResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/dashboard/user")
@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
public class UserDashboardController {

    private final UserDashboardService dashboardService;

    public UserDashboardController(
            UserDashboardService dashboardService
    ) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public UserDashboardResponse dashboard(
            @RequestParam(defaultValue = "8") int top,
            @RequestParam(defaultValue = "5") int recent,
            @AuthenticationPrincipal Jwt jwt
    ) {
        int safeTop = clamp(top, 1, 30);
        int safeRecent = clamp(recent, 1, 20);

        return dashboardService.getDashboard(
                UUID.fromString(jwt.getSubject()),
                safeTop,
                safeRecent
        );
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
