package com.euraxessafrica.importation.dto;

public record ImportErrorResponse(
        long id,
        int rowNumber,
        String fieldName,
        String message,
        String rawData
) {
}
