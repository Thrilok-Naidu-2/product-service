package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.service.ProductStatusEventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json"})
public class ProductStatusEventController {

	private final ProductStatusEventService productStatusEventService;

	ProductStatusEventController(final ProductStatusEventService productStatusEventService) {
		this.productStatusEventService = productStatusEventService;
	}

	/**
	 * Get Product based on productId.
	 * @param productId is id of product.
	 * @return {@link Product}
	 */
	@RequestMapping(value = "/v1/productstatus/id/{productId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ProductStatusEvent> getProductStatusEventByProductId(@PathVariable final String productId) {
		return new ResponseEntity<>(productStatusEventService.getFirstProductStatusEventByProductIdAndStatus(productId, "05"), HttpStatus.OK);
	}

}