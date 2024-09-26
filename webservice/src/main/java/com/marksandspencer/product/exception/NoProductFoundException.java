package com.marksandspencer.product.exception;

/**
 * Created by b8280463 on 08/03/2017.
 */
public class NoProductFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private static final boolean WRITEABLE_STACK_TRACE = false; // To remove logging of stacktrace for Checked Exceptions(default true)

    public NoProductFoundException(final String message) {
        super(message, null, true, WRITEABLE_STACK_TRACE);
    }

}
