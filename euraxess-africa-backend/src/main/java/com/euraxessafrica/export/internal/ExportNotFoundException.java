package com.euraxessafrica.export.internal;

import java.util.UUID;

public class ExportNotFoundException extends RuntimeException {

    ExportNotFoundException(UUID id) {
        super("Export not found: " + id);
    }
}
