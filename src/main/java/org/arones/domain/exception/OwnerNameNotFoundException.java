package org.arones.domain.exception;

public class OwnerNameNotFoundException extends RuntimeException {

    public OwnerNameNotFoundException(String message) {
        super(message);
    }

    public OwnerNameNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
