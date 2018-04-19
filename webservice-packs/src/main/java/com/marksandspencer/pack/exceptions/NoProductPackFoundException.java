package com.marksandspencer.pack.exceptions;


public class NoProductPackFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public NoProductPackFoundException(final String message) {
		super(message);
	}
}
