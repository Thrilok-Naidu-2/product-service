package com.marksandspencer.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.domain.wrappers.request.ProductIds;
import com.marksandspencer.product.domain.wrappers.request.SearchableValues;
import com.marksandspencer.product.domain.wrappers.response.ProductWithDeliveryDataList;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.service.SupplyChainService;
import com.marksandspencer.utils.json.util.JsonValidationUtils;
import com.networknt.schema.ValidationMessage;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json"})
public class SupplyChainController {

    private static final String RAML_REQUEST_PATH = "contract/raml/requests";

    private static final String SCHEMA_PRODUCT_IDS_REQUEST_PATH = "request-details-deliverydata-productIds.schema.json";

    private final SupplyChainService supplyChainService;

    private final JsonValidationUtils jsonValidationUtils;

    SupplyChainController(final SupplyChainService supplyChainService) {
        this.supplyChainService = supplyChainService;
        this.jsonValidationUtils = new JsonValidationUtils(RAML_REQUEST_PATH, new ObjectMapper());
    }


    @Operation(summary = "This will return DeliveryData by productId.")
    @RequestMapping(value = "/v1/context/supplychain/id/{productId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<ProductWithDeliveryData> getProductByProductId(@PathVariable final String productId) {
        return new ResponseEntity<ProductWithDeliveryData>(supplyChainService.getDeliveryDataByProductId(productId), HttpStatus.OK);
    }

    @Operation(summary = "This will return list of DeliveryData by productIds.")
    @RequestMapping(value = "/v1/context/supplychain/ids", method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<ProductWithDeliveryDataList> getProductsWithDeliveryDataByProductIds(@Valid @RequestBody final ProductIds productIds) {
        validateSearchRequest(SCHEMA_PRODUCT_IDS_REQUEST_PATH, productIds);
        final List<ProductWithDeliveryData> deliveryDataList = supplyChainService.getDeliveryDataListByProductIds(productIds.getProductId());
        return new ResponseEntity<>(new ProductWithDeliveryDataList(deliveryDataList), HttpStatus.OK);
    }

    private void validateSearchRequest(final String schemaPath, final SearchableValues searchValues) {
        Set<ValidationMessage> jsonValidationMessageSet = jsonValidationUtils.validateObjectAgainstSchema(searchValues, schemaPath);
        if (!jsonValidationMessageSet.isEmpty()) {
            throw new ValidationException(jsonValidationMessageSet.toString());
        }
    }
}