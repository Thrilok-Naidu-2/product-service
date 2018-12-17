package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.ProductStatusEventListing;
import com.marksandspencer.product.domain.request.ProductIds;
import com.marksandspencer.product.domain.response.ProductStatusEventsList;
import com.marksandspencer.product.domain.response.ProductStatusEventList;
import com.marksandspencer.product.helper.Constant;
import com.marksandspencer.product.service.ProductStatusEventService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json"})
public class ProductStatusEventController {

	private final ProductStatusEventService productStatusEventService;

	ProductStatusEventController(final ProductStatusEventService productStatusEventService) {
		this.productStatusEventService = productStatusEventService;
	}

	@RequestMapping(value = "/v1/firstlive/listing", method = RequestMethod.GET, produces = "application/json")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")})
	public ResponseEntity<ProductStatusEventList> getAllProducts(final Pageable pageable,
																 @RequestParam(value = "updatedFromDate", required = false) final String updatedFromDate,
																 @RequestParam(value = "updatedToDate", required = false) final String updatedToDate,
																 @RequestParam(value = "assortmentListType", required = false) final String assortmentListType
	) {
		return new ResponseEntity(new ProductStatusEventList((PageImpl<ProductStatusEventListing>) productStatusEventService.getProductStatusEventListing(pageable)), HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/firstlive/id/{productId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ProductStatusEvent> getFirstLiveProductByProductId(@PathVariable final String productId) {
		return new ResponseEntity<>(productStatusEventService.getFirstProductStatusEventByProductIdAndStatus(productId, Constant.PRODUCT_LIVE_STATUS), HttpStatus.OK);
	}

	@RequestMapping(value = {"/v1/firstlive/ids"}, method = RequestMethod.POST , consumes = {MediaType.APPLICATION_JSON_VALUE}, produces = {MediaType.APPLICATION_JSON_VALUE})
	public ResponseEntity<ProductStatusEventsList> getFirstLiveProductsByProductIds(@Valid @RequestBody final ProductIds productIds) {
		return new ResponseEntity<>(new ProductStatusEventsList(productStatusEventService.getProductStatusEventsByProductIds(productIds.getProductId(), Constant.PRODUCT_LIVE_STATUS)), HttpStatus.OK);
	}

}