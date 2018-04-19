package com.marksandspencer.pack.controller;

import com.marksandspencer.pack.domain.response.MessageResponse;
import com.marksandspencer.pack.exceptions.NoProductPackFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.UUID;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String COLON = "  :  ";

    @ExceptionHandler(NoProductPackFoundException.class)
    public ResponseEntity<MessageResponse> noProductPackFoundExceptionHandler(final NoProductPackFoundException ex) {
        String errorRef = logError(ex);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), HttpStatus.NOT_FOUND);
    }

    private String logError(Exception ex) {
        String errorRef = "Error Reference: " + UUID.randomUUID();
        logger.error(errorRef, ex);
        return errorRef;
    }
}
