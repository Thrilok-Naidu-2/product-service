package com.marksandspencer.product.exception;

/**
 * Created by b8280463 on 08/03/2017.
 */
public class ProductAlreadyExistsException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ProductAlreadyExistsException(final String message) {
		super(message);
	}
}
