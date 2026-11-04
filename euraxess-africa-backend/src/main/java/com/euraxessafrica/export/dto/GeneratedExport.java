package com.euraxessafrica.export.dto;

import com.euraxessafrica.export.ExportFormat;

import java.util.UUID;

public record GeneratedExport(
        UUID exportId,
        String fileName,
        ExportFormat format,
        String contentType,
        byte[] bytes
) {
}
