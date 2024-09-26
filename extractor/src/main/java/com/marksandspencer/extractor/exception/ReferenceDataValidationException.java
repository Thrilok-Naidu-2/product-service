package com.marksandspencer.extractor.exception;

public class ReferenceDataValidationException extends RuntimeException {

    public ReferenceDataValidationException(final String message) {
        super(message);
    }

    public ReferenceDataValidationException(final String message, final Throwable cause) {
        super(message, cause);
    }

}