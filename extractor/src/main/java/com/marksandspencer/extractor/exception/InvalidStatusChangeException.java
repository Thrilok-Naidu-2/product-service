package com.marksandspencer.extractor.exception;

public class InvalidStatusChangeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidStatusChangeException(final String message) {
        super(message);
    }
}
