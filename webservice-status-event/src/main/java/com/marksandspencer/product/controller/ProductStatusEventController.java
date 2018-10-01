package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.request.ProductIds;
import com.marksandspencer.product.domain.response.ProductStatusEventsList;
import com.marksandspencer.product.service.ProductStatusEventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json"})
public class ProductStatusEventController {

	private final String status = "05";

	private final ProductStatusEventService productStatusEventService;

	ProductStatusEventController(final ProductStatusEventService productStatusEventService) {
		this.productStatusEventService = productStatusEventService;
	}

	@RequestMapping(value = "/v1/productstatus/id/{productId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ProductStatusEvent> getProductStatusEventByProductId(@PathVariable final String productId) {
		return new ResponseEntity<>(productStatusEventService.getFirstProductStatusEventByProductIdAndStatus(productId, status), HttpStatus.OK);
	}

	@RequestMapping(value = {"/v1/productstatus/ids"}, method = RequestMethod.POST , consumes = {MediaType.APPLICATION_JSON_VALUE}, produces = {MediaType.APPLICATION_JSON_VALUE})
	public ResponseEntity<ProductStatusEventsList> getProductStatusEventByProductIds(@Valid @RequestBody final ProductIds productIds) {
		return new ResponseEntity<>(new ProductStatusEventsList(productStatusEventService.getProductStatusEventsByProductIds(productIds.getProductId(), status)), HttpStatus.OK);
	}

}