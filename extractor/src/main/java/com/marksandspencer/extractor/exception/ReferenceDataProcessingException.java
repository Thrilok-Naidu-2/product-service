package com.marksandspencer.extractor.exception;

public class ReferenceDataProcessingException extends RuntimeException {

    public ReferenceDataProcessingException(final String message) {
        super(message);
    }

    public ReferenceDataProcessingException(final String message, final Throwable cause) {
        super(message, cause);
    }

}