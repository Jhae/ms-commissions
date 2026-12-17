package org.arones.domain.exception;

public class NotAllowedCurrencyException extends RuntimeException {

    public NotAllowedCurrencyException(String message) {
        super(message);
    }

    public NotAllowedCurrencyException(String message, Throwable cause) {
        super(message, cause);
    }
}
