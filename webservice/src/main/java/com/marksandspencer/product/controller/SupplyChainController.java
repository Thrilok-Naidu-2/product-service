package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.service.SupplyChainService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json"})
public class SupplyChainController {

	private final SupplyChainService supplyChainService;

	SupplyChainController(final SupplyChainService supplyChainService) {
		this.supplyChainService = supplyChainService;
	}


	@RequestMapping(value = "/v1/context/supplychain/id/{productId}", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<ProductWithDeliveryData> getProductByProductId(@PathVariable final String productId) {
		return new ResponseEntity<ProductWithDeliveryData>(supplyChainService.getDeliveryDataByProductId(productId), HttpStatus.OK);
	}


}