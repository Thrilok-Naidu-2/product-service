package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.ProductDataExtractConstants;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.helper.ProductRequestBuilder;
import com.marksandspencer.dataextract.helper.ProductRequestValidator;
import com.marksandspencer.dataextract.service.DataExtractService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/products/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductExtractController extends AbstractExtractController {

    @Autowired
    public ProductExtractController(
            @Qualifier("productDataExtractService") DataExtractService dataExtractService,
            @Qualifier("productExtractResponseBuilder") ResponseBuilder responseBuilder,
            @Qualifier("productRequestBuilder") final ProductRequestBuilder productRequestBuilder,
            @Qualifier("productRequestValidator") final ProductRequestValidator productRequestValidator) {
        super(dataExtractService, responseBuilder, productRequestBuilder, productRequestValidator);
    }

    @RequestMapping(value = "/dataextract/bom", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getBomDataExtract(final HttpServletRequest request) {
        return super.getDataExtract(ProductDataExtractConstants.EXTRACT_STATUS_BOM_RECORD_NAME, request);
    }

    @RequestMapping(value = "/dataextract/candh", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getCandhDataExtract(final HttpServletRequest request) {

        return super.getDataExtract(ProductDataExtractConstants.EXTRACT_STATUS_CANDH_RECORD_NAME, request);
    }

    @RequestMapping(value = "/dataextract/foods", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getFoodDataExtract(final HttpServletRequest request) {
        return super.getDataExtract(ProductDataExtractConstants.EXTRACT_STATUS_FOOD_RECORD_NAME, request);
    }

    @RequestMapping(value = "/dataextract/foods/deltas", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getFoodDeltaDataExtract(final HttpServletRequest request, @RequestParam(value = "updatedSince") final String updatedSince) {
        validateDate(updatedSince);
        return super.getDataExtract(ProductDataExtractConstants.EXTRACT_STATUS_FOOD_DELTA_RECORD_NAME, request, updatedSince);
    }

    @RequestMapping(value = "/dataextract", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getFullDataExtract(final HttpServletRequest request) {

        return super.getDataExtract(ProductDataExtractConstants.EXTRACT_STATUS_FULL_RECORD_NAME, request);
    }

    @RequestMapping(value = "/dataextract/deletedProducts", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDeletedProductsDataExtract(HttpServletRequest request) {
        return super.getDataExtract(ProductDataExtractConstants.EXTRACT_STATUS_DELETED_RECORD_NAME, request);
    }

}
