package com.euraxessafrica.search.internal;

public class InvalidSearchSortException extends RuntimeException {

    InvalidSearchSortException(String sortBy) {
        super("Unsupported sort field: " + sortBy);
    }
}
