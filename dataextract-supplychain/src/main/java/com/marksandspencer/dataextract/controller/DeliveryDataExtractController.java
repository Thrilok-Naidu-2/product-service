package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/delivery/v1")
public class DeliveryDataExtractController {

    private final DataExtractService dataExtractService;

    private final ResponseBuilder responseBuilder;

    @Autowired
    public DeliveryDataExtractController(final DataExtractService dataExtractService, @Qualifier("deliveryExtractResponseBuilder") final ResponseBuilder responseBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
    }

    @RequestMapping(value = "/context/dataextract/supplyChainMethod/deliveryData", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtractDeliveryData()  {

        final DataExtractStatus dataExtractStatus = dataExtractService.extractDeliveryData();

        final DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<DataExtractResponse>(response, statusCode);
    }


    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(final Throwable throwable) {
        final DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(throwable);
        return new ResponseEntity<>(dataExtractResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
