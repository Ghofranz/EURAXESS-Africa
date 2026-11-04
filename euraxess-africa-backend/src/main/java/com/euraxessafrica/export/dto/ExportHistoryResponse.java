package com.euraxessafrica.export.dto;

import com.euraxessafrica.export.ExportFormat;
import com.euraxessafrica.export.ExportStatus;

import java.time.Instant;
import java.util.UUID;

public record ExportHistoryResponse(
        UUID id,
        String fileName,
        ExportFormat format,
        ExportStatus status,
        int rowCount,
        UUID exportedBy,
        String criteriaJson,
        String errorMessage,
        Instant startedAt,
        Instant completedAt
) {
}
