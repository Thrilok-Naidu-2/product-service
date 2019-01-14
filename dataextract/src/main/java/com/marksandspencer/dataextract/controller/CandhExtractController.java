package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.ProductDataExtractConstants;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(value = "/api/products/v1")
public class CandhExtractController extends AbstractExtractController {

    @Autowired
    public CandhExtractController(
            @Qualifier("candhExtractDataExtractService") DataExtractService dataExtractService,
            @Qualifier("candhExtractResponseBuilder") ResponseBuilder responseBuilder) {
        super(dataExtractService, responseBuilder);
    }

    @RequestMapping(value = "/dataextract/candh", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtract(final HttpServletRequest request) {

        return super.getDataExtract(ProductDataExtractConstants.GET_PRODUCTS_CANDH, request);
    }

}
