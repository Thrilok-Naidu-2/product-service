package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.domain.wrappers.response.ProductList;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.service.ProductMetaService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;

@RestController
@RequestMapping(value = "/api/meta", produces = {"application/json"})
public class ProductMetaController {

	private final ProductMetaService productMetaService;

	ProductMetaController(final ProductMetaService productMetaService) {
		this.productMetaService = productMetaService;
	}

	/**
	 * Get Product Listing.
	 *
	 * @return {@link ProductList}
	 */

	@RequestMapping(value = "/count", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<ProductCountResponse> getProductsCount(final Pageable pageable) {
		final ProductCountResponse result = productMetaService.getProductsCount();
		return new ResponseEntity(result, HttpStatus.OK);
	}

	@RequestMapping(value = "/data/integrity", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<ProductIntegrityData> getDataIntegrityStatusForIdocNumbers(
												@RequestParam(required = true, value = "fromdate", defaultValue = "") final String fromdate,
												@RequestParam(required = true, value = "todate", defaultValue = "") final String todate,
												@RequestParam(required = true) MultipartFile file) {
		ProductIntegrityData result = null;
		try {
			result = productMetaService.reconcileProductData(fromdate, todate, file);
		} catch (IOException e) {
			throw new ValidationException("Unable to read file Contents" + e.getMessage());
		} catch (ParseException e) {
			throw new ValidationException("Unable to parse date " + e.getMessage());
		}
		return new ResponseEntity(result, HttpStatus.OK);
	}
}