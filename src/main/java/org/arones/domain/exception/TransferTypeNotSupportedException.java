package org.arones.domain.exception;

public class TransferTypeNotSupportedException extends RuntimeException {

    public TransferTypeNotSupportedException(String message) {
        super(message);
    }

    public TransferTypeNotSupportedException(String message, Throwable cause) {
        super(message, cause);
    }
}
