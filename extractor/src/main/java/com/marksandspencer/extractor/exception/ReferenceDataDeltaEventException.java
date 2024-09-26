package com.marksandspencer.extractor.exception;

public class ReferenceDataDeltaEventException extends RuntimeException  {

    private static final long serialVersionUID = 1L;

    public ReferenceDataDeltaEventException(final String message) {
        super(message);
    }

    public ReferenceDataDeltaEventException(final String message, final Throwable cause) {
        super(message, cause);
    }

}
