package com.euraxessafrica.importation.dto;

import com.euraxessafrica.importation.ImportFileType;
import com.euraxessafrica.importation.ImportMode;
import com.euraxessafrica.importation.ImportStatus;

import java.time.Instant;
import java.util.UUID;

public record ImportSummaryResponse(
        UUID id,
        String fileName,
        ImportFileType fileType,
        ImportMode mode,
        ImportStatus status,
        boolean dryRun,
        int totalRows,
        int successfulRows,
        int createdRows,
        int updatedRows,
        int skippedRows,
        int failedRows,
        UUID importedBy,
        Instant startedAt,
        Instant completedAt
) {
}
