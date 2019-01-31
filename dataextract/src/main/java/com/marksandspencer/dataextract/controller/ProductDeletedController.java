package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.ProductDataExtractConstants;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.helper.ProductRequestBuilder;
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
public class ProductDeletedController extends AbstractExtractController {

	@Autowired
	public ProductDeletedController(
			@Qualifier("deletedProductsDataExtractService") DataExtractService dataExtractService,
			@Qualifier("deletedProductsResponseBuilder") ResponseBuilder responseBuilder,
			@Qualifier("productRequestBuilder") final ProductRequestBuilder productRequestBuilder) {
		super(dataExtractService, responseBuilder, productRequestBuilder);
	}

	@RequestMapping(value = "/dataextract/deletedProducts", method = RequestMethod.GET)
	public ResponseEntity<DataExtractResponse> getDeletedProductsDataExtract(HttpServletRequest request) {
		return super.getDataExtract(ProductDataExtractConstants.EXTRACT_STATUS_DELETED_RECORD_NAME, request);
	}
}
