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
public class FoodsExtractController extends AbstractExtractController {

    @Autowired
    public FoodsExtractController(
            @Qualifier("foodsExtractDataExtractService") DataExtractService dataExtractService,
            @Qualifier("foodsExtractResponseBuilder") ResponseBuilder responseBuilder) {
        super(dataExtractService, responseBuilder);
    }

    @RequestMapping(value = "/dataextract/foods", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtract(final HttpServletRequest request) {
        return super.getDataExtract(ProductDataExtractConstants.GET_PRODUCT_FOOD, request);
    }

}
