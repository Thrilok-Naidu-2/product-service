package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.response.MessageResponse;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ServerException;
import com.marksandspencer.product.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.UUID;
import java.util.regex.PatternSyntaxException;

import static org.springframework.web.context.request.WebRequest.SCOPE_REQUEST;


@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String ERROR_REF =  "Error Reference: ";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String ERROR_LOG_FOR_INVALID_PRODUCTTYPE = "No enum constant com.marksandspencer.product.domain.ProductEnums.Barcodes";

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
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers, HttpStatusCode httpStatusCode, WebRequest request) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(httpStatusCode)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, SCOPE_REQUEST);
        }
        String errorRef = logError(ex);
        HttpStatus httpStatus = HttpStatus.valueOf(httpStatusCode.value());
        return new ResponseEntity<>(new MessageResponse(httpStatus.getReasonPhrase() + COLON + errorRef), headers, httpStatusCode);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<MessageResponse> handleMethodArgumentTypeMismatchException(final Exception ex) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        String errorRef = ERROR_REF + UUID.randomUUID();
        String methodName = ex.getMessage();
        String invalidTypeInput = methodName.substring(methodName.indexOf("] for value ") + 12);
        invalidTypeInput = invalidTypeInput.substring(0, invalidTypeInput.indexOf(";"));
        if (methodName.contains(ERROR_LOG_FOR_INVALID_PRODUCTTYPE)) {
            return noProductFoundExceptionHandler(new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + invalidTypeInput));
        } else {
            return new ResponseEntity<>(new MessageResponse(HttpStatus.BAD_REQUEST.getReasonPhrase() + COLON + errorRef), headers, HttpStatus.BAD_REQUEST);
        }
    }

    @ExceptionHandler(PatternSyntaxException.class)
    public ResponseEntity<MessageResponse> regexPatternSyntaxExceptionHandler(final PatternSyntaxException ex) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        String errorRef = logInfo(ex);
        return new ResponseEntity<>(new MessageResponse(HttpStatus.BAD_REQUEST.getReasonPhrase() + COLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }

    private String logError(Exception ex) {
        String errorRef = ERROR_REF + UUID.randomUUID();
        logger.error(errorRef, ex);
        return errorRef;
    }

    private String logInfo(Exception ex) {
        String infoRef = ERROR_REF + UUID.randomUUID();
        logger.info(infoRef, ex);
        return infoRef;
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode httpStatusCode, WebRequest request) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        String infoRef = logInfo(ex);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpHeaders headers, HttpStatusCode httpStatusCode, WebRequest request) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        String infoRef = logInfo(ex);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), headers, HttpStatus.BAD_REQUEST);
    }
}
