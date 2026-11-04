package com.euraxessafrica.importation.dto;

import java.util.List;

public record ImportDetailsResponse(
        ImportSummaryResponse summary,
        List<ImportErrorResponse> errors
) {
}
