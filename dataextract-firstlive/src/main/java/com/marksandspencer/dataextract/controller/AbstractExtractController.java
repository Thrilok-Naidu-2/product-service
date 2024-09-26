package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.StatusEventRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.Constant;
import com.marksandspencer.dataextract.service.DataExtractService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.UUID;

public abstract class AbstractExtractController {

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected final DataExtractService dataExtractService;

    protected final ResponseBuilder responseBuilder;

    HttpHeaders headers = new HttpHeaders();


    protected AbstractExtractController(DataExtractService dataExtractService, ResponseBuilder responseBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
    }

    protected ResponseEntity<DataExtractResponse> getDataExtract(final HttpServletRequest request)  {
        final StatusEventRequest statusEventRequest = new StatusEventRequest(Constant.PRODUCT_LIVE_STATUS, getRequestUrl(request));
        DataExtractStatus dataExtractStatus = dataExtractService.extractDataByStatus(statusEventRequest);
        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        return new ResponseEntity<>(response, statusCode);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(Throwable throwable) {
        UUID uuid = UUID.randomUUID();
        headers.setContentType(MediaType.APPLICATION_JSON);
        logger.error("Caught by generic exception handler. Reference: " + uuid, throwable);
        DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(ERROR_MESSAGE_HEAD + uuid);

        return new ResponseEntity<>(dataExtractResponse, headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private String getRequestUrl(final HttpServletRequest request) {
        return request.getQueryString() != null ? request.getRequestURI() + "?" + request.getQueryString() : request.getRequestURI();
    }

}
