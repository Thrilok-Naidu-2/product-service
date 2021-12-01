package com.marksandspencer.product.controller;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.domain.wrappers.request.ProductIds;
import com.marksandspencer.product.domain.wrappers.request.SearchableValues;
import com.marksandspencer.product.domain.wrappers.response.ProductWithDeliveryDataList;
import com.marksandspencer.product.exception.ServerException;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.service.SupplyChainService;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json"})
public class SupplyChainController {

	private final SupplyChainService supplyChainService;

    private final String ramlRequestPath = "/contract/raml/requests";

    private final String schemaProductIdsRequestPath = ramlRequestPath + "/request-details-deliverydata-productIds.schema.json";

	SupplyChainController(final SupplyChainService supplyChainService) {
		this.supplyChainService = supplyChainService;
	}


	@Operation(summary = "This will return DeliveryData by productId.")
	@RequestMapping(value = "/v1/context/supplychain/id/{productId}", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<ProductWithDeliveryData> getProductByProductId(@PathVariable final String productId) {
		return new ResponseEntity<ProductWithDeliveryData>(supplyChainService.getDeliveryDataByProductId(productId), HttpStatus.OK);
	}

	@Operation(summary = "This will return list of DeliveryData by productIds.")
	@RequestMapping(value = "/v1/context/supplychain/ids", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<ProductWithDeliveryDataList> getProductsWithDeliveryDataByProductIds(@Valid @RequestBody final ProductIds productIds) {
        validateSearchRequest(schemaProductIdsRequestPath, productIds);
        final List<ProductWithDeliveryData> deliveryDataList = supplyChainService.getDeliveryDataListByProductIds(productIds.getProductId());
        return new ResponseEntity<>(new ProductWithDeliveryDataList(deliveryDataList), HttpStatus.OK);
	}

    private void validateSearchRequest(final String schemaPath, final SearchableValues searchValues) {
        try {
            final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(searchValues, "resource:" + schemaPath);
            if (!report.isSuccess()) {
                throw new ValidationException(report.toString());
            }
        } catch (final IOException | ProcessingException e) {
            throw new ServerException("Unable to load json schema");
        }
    }
}