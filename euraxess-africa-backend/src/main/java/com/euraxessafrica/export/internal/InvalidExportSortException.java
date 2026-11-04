package com.euraxessafrica.export.internal;

public class InvalidExportSortException extends RuntimeException {

    InvalidExportSortException(String sortBy) {
        super("Unsupported sort field: " + sortBy);
    }
}
