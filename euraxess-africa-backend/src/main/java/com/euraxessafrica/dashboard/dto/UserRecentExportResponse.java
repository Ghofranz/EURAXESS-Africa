package com.euraxessafrica.dashboard.dto;

import java.time.Instant;
import java.util.UUID;

public record UserRecentExportResponse(
        UUID id,
        String fileName,
        String format,
        String status,
        int rowCount,
        Instant startedAt,
        Instant completedAt
) {
}
