package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.MessageResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.exception.ValidationException;
import com.marksandspencer.dataextract.helper.ProductRequestBuilder;
import com.marksandspencer.dataextract.helper.ProductRequestValidator;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.utils.exception.ApplicationNameMissing;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.UUID;

public abstract class AbstractExtractController {

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected final DataExtractService dataExtractService;

    protected final ResponseBuilder responseBuilder;

    private ProductRequestBuilder productRequestBuilder;

    private ProductRequestValidator productRequestValidator;

    private static final String SEMICOLON = "  ;  ";

    HttpHeaders headers = new HttpHeaders();


    protected AbstractExtractController(
            DataExtractService dataExtractService,
            ResponseBuilder responseBuilder,
            ProductRequestBuilder productRequestBuilder,
            ProductRequestValidator productRequestValidator) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
        this.productRequestBuilder = productRequestBuilder;
        this.productRequestValidator = productRequestValidator;
    }

    protected ResponseEntity<DataExtractResponse> getDataExtract(String queryType, HttpServletRequest request)  {

        ProductRequest productRequest = productRequestBuilder.extractQueryName(queryType)
                .url(getRequestUrl(request))
                .build();
        DataExtractStatus dataExtractStatus = dataExtractService.extractData(productRequest);

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }

    protected ResponseEntity<DataExtractResponse> getDataExtract(String queryType, HttpServletRequest request, String updatedSince) {
        productRequestBuilder.updatedSince(updatedSince);
        return getDataExtract(queryType, request);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(Throwable throwable) {
        UUID uuid = UUID.randomUUID();

        logger.error("Caught by generic exception handler. Reference: " + uuid, throwable);

        DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(ERROR_MESSAGE_HEAD + uuid);

        headers.setContentType(MediaType.APPLICATION_JSON);

        return new ResponseEntity<>(dataExtractResponse, headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<DataExtractResponse> validationExceptionHandler(final ValidationException ex) {
        UUID uuid = UUID.randomUUID();

        logger.info("Caught by validation exception handler. Reference: " + uuid, ex);

        headers.setContentType(MediaType.APPLICATION_JSON);

        DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(ex.getMessage()  + ":" + uuid);

        return new ResponseEntity<>(dataExtractResponse, headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler (ApplicationNameMissing.class)
    public ResponseEntity<MessageResponse> applicationNameMissingExceptionHandler(final ApplicationNameMissing ex) {
        String errorRef = logInfo(ex);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + SEMICOLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<MessageResponse> handleMissingParameterException(MissingServletRequestParameterException ex) {
        String errorRef = logInfo(ex);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + SEMICOLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }

    private String getRequestUrl(final HttpServletRequest request) {
        return request.getQueryString() != null ? request.getRequestURI() + "?" + request.getQueryString() : request.getRequestURI();
    }

    public void validateDate(final String dateText) {
        productRequestValidator.validateDate(dateText);
    }

    private String logInfo(Exception ex) {
        String infoRef = "Error Reference: " + UUID.randomUUID();
        logger.info(infoRef, ex);
        return infoRef;
    }
}
