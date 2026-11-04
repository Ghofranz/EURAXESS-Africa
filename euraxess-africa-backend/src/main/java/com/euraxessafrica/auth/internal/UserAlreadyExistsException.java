package com.euraxessafrica.auth.internal;

public class UserAlreadyExistsException extends RuntimeException {

    UserAlreadyExistsException(String message) {
        super(message);
    }
}
