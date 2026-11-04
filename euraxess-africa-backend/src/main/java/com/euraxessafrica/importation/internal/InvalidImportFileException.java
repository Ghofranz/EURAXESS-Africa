package com.euraxessafrica.importation.internal;

public class InvalidImportFileException extends RuntimeException {

    InvalidImportFileException(String message) {
        super(message);
    }

    InvalidImportFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
