package com.euraxessafrica.contact.internal;

import java.util.UUID;

public class ContactNotFoundException extends RuntimeException {
    ContactNotFoundException(UUID id) {
        super("Contact not found: " + id);
    }
}
