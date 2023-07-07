package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ProductConstant;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.exception.InvalidStatusCodeException;
import com.marksandspencer.dataextract.helper.ProductRequestBuilder;
import com.marksandspencer.dataextract.helper.ProductStatusValidator;
import com.marksandspencer.dataextract.service.ParallelDataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(value = "/api/products/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductDataExtractController {

    private final ParallelDataExtractService parallelDataExtractService;

    private final ProductRequestBuilder productRequestBuilder;

    private final ResponseBuilder responseBuilder;

    private final ProductStatusValidator productStatusValidator;

    HttpHeaders headers = new HttpHeaders();

    @Autowired
    public ProductDataExtractController(@Qualifier("parallelDataExtractService") final ParallelDataExtractService parallelDataExtractService,
                                        @Qualifier("productRequestBuilder") final ProductRequestBuilder productRequestBuilder,
                                        @Qualifier("parallelExtractResponseBuilder") final ResponseBuilder responseBuilder,
                                        @Qualifier("productStatusValidator") final ProductStatusValidator productStatusValidator) {
        this.parallelDataExtractService = parallelDataExtractService;
        this.productRequestBuilder = productRequestBuilder;
        this.responseBuilder = responseBuilder;
        this.productStatusValidator = productStatusValidator;
    }

    @RequestMapping(value = "/context/dataextract/supplyChainMethod", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtract(@RequestParam(value = "status", required = false) final String status, final HttpServletRequest request) throws Exception {

        productStatusValidator.validateStatusCode(status);

        final ProductRequest productRequest =  productRequestBuilder.url(getRequestUrl(request))
                .extractType(ProductConstant.SUPPLY_CHAIN).status(status).build();
        final DataExtractStatus dataExtractStatus = parallelDataExtractService.extractData(productRequest);
        final DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus, ProductConstant.SUPPLY_CHAIN);
        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        return new ResponseEntity<>(response, statusCode);
    }

    private String getRequestUrl(final HttpServletRequest request) {
        return request.getQueryString() != null ? request.getRequestURI() + "?" + request.getQueryString() : request.getRequestURI();
    }


    @ExceptionHandler(InvalidStatusCodeException.class)
    public ResponseEntity<DataExtractResponse> invalidStatusCodeExceptionHandler(final InvalidStatusCodeException invalidStatusCodeException) {

        headers.setContentType(MediaType.APPLICATION_JSON);
        final DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(invalidStatusCodeException);
        return new ResponseEntity<>(dataExtractResponse, headers,  HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(final Throwable throwable) {

        headers.setContentType(MediaType.APPLICATION_JSON);
        final DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(throwable);
        return new ResponseEntity<>(dataExtractResponse, headers,  HttpStatus.INTERNAL_SERVER_ERROR);
    }



}
