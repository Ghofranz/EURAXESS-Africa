package com.euraxessafrica.importation.internal;

import java.util.UUID;

public class ImportNotFoundException extends RuntimeException {

    ImportNotFoundException(UUID id) {
        super("Import not found: " + id);
    }
}
