package com.marksandspencer.extractor.exception;

public class NoCurrentVersionFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public NoCurrentVersionFoundException(final String message) {
		super(message);
	}

	public NoCurrentVersionFoundException(final String message, final Throwable cause) {
		super(message, cause);
	}

}
