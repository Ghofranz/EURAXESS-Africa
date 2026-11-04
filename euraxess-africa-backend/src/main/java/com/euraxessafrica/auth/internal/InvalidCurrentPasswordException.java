package com.euraxessafrica.auth.internal;

public class InvalidCurrentPasswordException extends RuntimeException {

    InvalidCurrentPasswordException(String message) {
        super(message);
    }
}
