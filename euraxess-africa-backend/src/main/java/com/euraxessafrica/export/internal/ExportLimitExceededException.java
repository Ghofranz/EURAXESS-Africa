package com.euraxessafrica.export.internal;

public class ExportLimitExceededException extends RuntimeException {

    ExportLimitExceededException(int maxRows) {
        super(
                "Export result exceeds the configured limit of "
                        + maxRows
                        + " contacts. Apply filters and try again."
        );
    }
}
