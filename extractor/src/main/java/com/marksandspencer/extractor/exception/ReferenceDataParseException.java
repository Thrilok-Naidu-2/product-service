package com.marksandspencer.extractor.exception;

public class ReferenceDataParseException extends RuntimeException {

    public ReferenceDataParseException(final String message) {
        super(message);
    }

    public ReferenceDataParseException(final String message, final Throwable cause) {
        super(message, cause);
    }

}
