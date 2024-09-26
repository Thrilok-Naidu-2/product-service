package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.response.MessageResponse;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ServerException;
import com.marksandspencer.product.exception.ValidationException;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.UUID;


@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String COLON = "  :  ";

    HttpHeaders headers = new HttpHeaders();

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleException(final Exception ex) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        String errorRef = logError(ex);

        return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(value = { ValidationException.class })
    protected ResponseEntity<MessageResponse> handleSchemaValidationExceptions(ValidationException ex) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        String errorRef = logInfo(ex);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()  + COLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ServerException.class)
    public ResponseEntity<MessageResponse> serverExceptionHandler(final ServerException ex) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        String errorRef = logError(ex);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NoProductFoundException.class)
    public ResponseEntity<MessageResponse> noProductFoundExceptionHandler(final NoProductFoundException ex) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        String errorRef = logInfo(ex);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.NOT_FOUND);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(@NotNull Exception ex, Object body,
                                                             @NotNull HttpHeaders headers, @NotNull HttpStatusCode httpStatusCode, WebRequest request) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(httpStatusCode)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
        }
        String errorRef = logError(ex);
        HttpStatus httpStatus = HttpStatus.valueOf(httpStatusCode.value());
        return new ResponseEntity<Object>(new MessageResponse(httpStatus.getReasonPhrase() + COLON + errorRef), headers, httpStatusCode);
    }

    private String logError(Exception ex) {
        String errorRef = "Error Reference: " + UUID.randomUUID();
        logger.error(errorRef, ex);
        return errorRef;
    }

    private String logInfo(Exception ex) {
        String infoRef = "Error Reference: " + UUID.randomUUID();
        logger.info(infoRef, ex);
        return infoRef;
    }

}