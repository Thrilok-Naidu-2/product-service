package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.domain.wrappers.response.ProductList;
import com.marksandspencer.product.service.ProductMetaService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/meta", produces = {"application/json"})
public class ProductMetaController {

	private final ProductMetaService productMetaService;

	ProductMetaController(final ProductMetaService productMetaService) {
		this.productMetaService = productMetaService;
	}

    /**
     * Get Product Listing.
     * @return {@link ProductList}
     */

	@RequestMapping(value = "/count", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<ProductCountResponse> getProductsCount(final Pageable pageable) {
		final ProductCountResponse result = productMetaService.getProductsCount();
		return new ResponseEntity(result,  HttpStatus.OK);
	}


	/**
	@RequestMapping(value = "/v1/search", method = RequestMethod.GET, produces = "application/json")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")})
	public ResponseEntity<ProductList> searchProducts(
			final Pageable pageable,
			@RequestParam(value = "productId", required = false) final String idRegex,
			@RequestParam(value = "productDescription", required = false) final String descriptionRegex,
			@RequestParam(value = "barcode", required = false) final String barcodeRegex,
			@RequestParam(value = "strokeNumber", required = false) final String strokeRegex,
			@RequestParam(value = "colourCode", required = false) final String colourCodeRegex,
			@RequestParam(value = "assortmentListType", required = false) final String assortmentListTypeRegex,
			@RequestParam(value = "status", required = false) final String statusRegex) {


		final ProductList productList = new ProductList((PageImpl<ProductListing>) productService.searchProductsByParamValueRegex(idRegex, descriptionRegex, barcodeRegex, strokeRegex, colourCodeRegex, assortmentListTypeRegex, statusRegex, pageable));

		return new ResponseEntity(productList, HttpStatus.OK);
	}

	@RequestMapping(value = "/api/admin/data/integrity", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<MessageResponse> getGroupsByGroupingWithHierarchyLevel8WithOptionalStrokeFilter(@RequestParam(required = true, value = "date", defaultValue = "") final String inputdate,@RequestParam(required = true) MultipartFile file) {
		MessageResponse msg=new MessageResponse();
		return new ResponseEntity(msg, HttpStatus.OK);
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
	*/
}