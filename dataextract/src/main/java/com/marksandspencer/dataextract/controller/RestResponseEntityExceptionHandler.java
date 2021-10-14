package com.marksandspencer.dataextract.controller;


import com.marksandspencer.dataextract.domain.response.MessageResponse;
import com.marksandspencer.utils.exception.ApplicationNameMissing;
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

    private static final String SEMICOLON = "  ;  ";

    @ExceptionHandler (ApplicationNameMissing.class)
    public ResponseEntity<MessageResponse> applicationNameMissingExceptionHandler(final ApplicationNameMissing ex) {
        String errorRef = logInfo(ex);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + SEMICOLON + errorRef), HttpStatus.BAD_REQUEST);
    }

    private String logInfo(Exception ex) {
        String infoRef = "Error Reference: " + UUID.randomUUID();
        logger.info(infoRef, ex);
        return infoRef;
    }
}
