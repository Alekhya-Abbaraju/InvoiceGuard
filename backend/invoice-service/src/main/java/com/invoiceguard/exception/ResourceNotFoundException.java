package com.invoiceguard.exception;

/** Thrown when a requested record (for example an invoice) does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
