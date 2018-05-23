package com.marksandspencer.product.controller;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.wrappers.request.BarcodesListWrapper;
import com.marksandspencer.product.domain.wrappers.request.HierarchyLevel8Values;
import com.marksandspencer.product.domain.wrappers.request.ProductIds;
import com.marksandspencer.product.domain.wrappers.request.SearchableValues;
import com.marksandspencer.product.domain.wrappers.request.StrokeNumbers;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.domain.wrappers.response.ProductList;
import com.marksandspencer.product.domain.wrappers.response.ProductListingList;
import com.marksandspencer.product.domain.wrappers.response.ProductsList;
import com.marksandspencer.product.exception.ServerException;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.service.ProductService;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json"})
public class ProductController {

	private final ProductService productService;

	@Value("${paging.postHierarchyLevel8Values.size.max}")
	private Integer maximumPageSizePostHierarchyLevel8Values = 100;

	private final String ramlRequestPath = "/contract/raml/requests";

	private final String schemaProductIdsRequestPath = ramlRequestPath + "/request-details-products-productIds.schema.json";

	private final String schemaHierarchyLevel8ValuesRequestPath = ramlRequestPath + "/request-post-hierarchy-level-8-values.schema.json";

	private final String schemaBarcodesRequestPath = ramlRequestPath + "/request-details-products-barcodes.schema.json";

	private final String schemaStrokeNumbersRequestPath = ramlRequestPath + "/request-post-stroke-numbers.schema.json";

	ProductController(final ProductService productService) {
		this.productService = productService;
	}

    /**
     * Get Product Listing.
     * @return {@link ProductList}
     */

	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET, produces = "application/json")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")
			})
	public ResponseEntity<ProductList> getAllProducts(final Pageable pageable) {
		return new ResponseEntity(new ProductList((PageImpl<ProductListing>) productService.getProductsListings(pageable)),  HttpStatus.OK);
	}

    /**
     * Get Product based on productId.
     * @param productId is id of product.
     * @return {@link Product}
     */
	@RequestMapping(value = "/v1/id/{productId}", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<Product> getProductByProductId(@PathVariable final String productId) {
		return new ResponseEntity<>(productService.getProductByProductId(productId), HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/bom/id/{productId}", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<ProductWithBom> getBillOfMaterialByProductId(@PathVariable final String productId) {
		return new ResponseEntity<>(productService.getBomByProductId(productId), HttpStatus.OK);
	}

	/**
	 * Search Product.
	 * @return {@link ProductList}
	 */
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

	@RequestMapping(value = "/v1/grouping/items", params = "grouping", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<GroupList> getGroupsByGroupingWithHierarchyLevel8WithOptionalStrokeFilter(
			@RequestParam(value = "grouping") final String grouping, @RequestParam(required = false, value = "stroke", defaultValue = "") final String strokeNumber, @Valid @RequestBody final HierarchyLevel8Values hierarchyLevel8Values) {
		final GroupList groups = productService.getGroupsByGroupingWithAttributeWithOptionalFilter(grouping, "hierarchyLevel8", hierarchyLevel8Values.getHierarchyLevel8(), "strokeNumber", strokeNumber);
		return new ResponseEntity(groups, HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/listing/items", method = RequestMethod.POST , consumes = {"application/json"}, produces = {"application/json"})
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")})
	public ResponseEntity<ProductList> getListingsByHierarchyLevel8WithStrokeFilter(final Pageable pageable, @Valid @RequestBody final HierarchyLevel8Values hierarchyLevel8Values, @RequestParam(required = false, value = "stroke", defaultValue = "") final String strokeNumber,
																		@RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod) {
		validateSearchRequest(schemaHierarchyLevel8ValuesRequestPath, hierarchyLevel8Values);
		final Pageable limitedPageable = new PageRequest(pageable.getPageNumber(), Math.min(pageable.getPageSize(), maximumPageSizePostHierarchyLevel8Values), pageable.getSort());
		return getProductListingByAttributeValuesWithOptionalFilter(limitedPageable, hierarchyLevel8Values, "strokeNumber", strokeNumber, "outletProduct", convertReplenishmentMethod(replenishmentMethod));
	}

	@RequestMapping(value = "/v1/grouping/strokes", params = "grouping", method = RequestMethod.POST, produces = "application/json")
	@ApiOperation(value = "/v1/grouping/strokes", nickname = "POST_strokes_grouping")
	public ResponseEntity<GroupList> getGroupsByGroupingWithStrokeNumberWithOptionalColourCodeFilter(
			@RequestParam(value = "grouping") final String grouping, @RequestParam(required = false, value = "colourCode", defaultValue = "") final String colourCode, @Valid @RequestBody final StrokeNumbers strokeNumbers) {
		final GroupList groups = productService.getGroupsByGroupingWithAttributeWithOptionalFilter(grouping, "strokeNumber", strokeNumbers.getStrokeNumber(), "colourCode", colourCode);
		return new ResponseEntity<>(groups, HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/listing/strokes", method = RequestMethod.POST , consumes = {"application/json"}, produces = {"application/json"})
	@ApiOperation(value = "/v1/listing/strokes", nickname = "POST_strokes_listing")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")})
	public ResponseEntity<ProductList> getListingsByStrokeNumberWithColourCodeFilter(final Pageable pageable, @Valid @RequestBody final StrokeNumbers strokeNumbers, @RequestParam(required = false, value = "colourCode", defaultValue = "") final String colourCode,
																		@RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod) {
		validateSearchRequest(schemaStrokeNumbersRequestPath, strokeNumbers);
		final Pageable limitedPageable = new PageRequest(pageable.getPageNumber(), Math.min(pageable.getPageSize(), maximumPageSizePostHierarchyLevel8Values), pageable.getSort());
		return getProductListingByAttributeValuesWithOptionalFilter(limitedPageable, strokeNumbers, "colourCode", colourCode, "outletProduct", convertReplenishmentMethod(replenishmentMethod));
	}

	/**
	 * Get Product based on barcode and status.
	 * @param barcode is a product identifier.
	 * @param status is product active.
	 * @return {@link Product}
	 */
	@RequestMapping(value = "/v1/details", method = RequestMethod.GET)
	public ResponseEntity<Product> getProductByBarcodeAndStatus(@RequestParam(value = "barcode") final String barcode,
																@RequestParam(value = "status", required = false ) final String status) {
		return new ResponseEntity<>(productService.getProductByBarcodeAndStatus(barcode, status), HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/details", method = RequestMethod.POST , consumes = {"application/json"}, produces = {"application/json"})
	public ResponseEntity<ProductsList> getProductId(@Valid @RequestBody final ProductIds productIds, @RequestParam(required = false, value = "stroke", defaultValue = "") final String stroke,
									   @RequestParam(required = false, value = "colourCode", defaultValue = "") final String colourCode, @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod) {
		return getProductsListResponseEntity(productIds, stroke, colourCode, replenishmentMethod);
	}

	@RequestMapping(value = "/v1/ids", method = RequestMethod.POST , consumes = {"application/json"}, produces = {"application/json"})
	public ResponseEntity<ProductsList> getProductsByIds(@Valid @RequestBody final ProductIds productIds, @RequestParam(required = false, value = "stroke", defaultValue = "") final String stroke,
													 @RequestParam(required = false, value = "colourCode", defaultValue = "") final String colourCode, @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod) {
		return getProductsListResponseEntity(productIds, stroke, colourCode, replenishmentMethod);
	}


	@RequestMapping(value = "/v1/details/item", method = RequestMethod.POST , consumes = {"application/json"}, produces = {"application/json"})
	@ApiImplicitParams({
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")})
	public ResponseEntity<ProductListingList> getProductsByHierarchyLevel8WithStrokeFilter(@Valid @RequestBody final HierarchyLevel8Values hierarchyLevel8Values,
																	   @RequestParam(value = "stroke", defaultValue = "") final String strokeNumber,
																	   @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod) {
		return getProductListingListResponseEntity(hierarchyLevel8Values, strokeNumber, replenishmentMethod);
	}

	@RequestMapping(value = "/v1/details/hierarchyLevel8Values", method = RequestMethod.POST , consumes = {"application/json"}, produces = {"application/json"})
	@ApiImplicitParams({
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")})
	public ResponseEntity<ProductListingList> getProductsByHierarchyLevel8ValuesWithStrokeFilter(@Valid @RequestBody final HierarchyLevel8Values hierarchyLevel8Values,
																						   @RequestParam(value = "stroke", defaultValue = "") final String strokeNumber,
																						   @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod) {
		return getProductListingListResponseEntity(hierarchyLevel8Values, strokeNumber, replenishmentMethod);
	}

	private ResponseEntity<ProductListingList> getProductListingListResponseEntity(final @Valid @RequestBody HierarchyLevel8Values hierarchyLevel8Values,
																				   final @RequestParam(value = "stroke", defaultValue = "") String strokeNumber,
																				   final @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") String replenishmentMethod) {
		validateSearchRequest(schemaHierarchyLevel8ValuesRequestPath, hierarchyLevel8Values);
		return getProductListingByAttributeValuesWithOptionalFilter(hierarchyLevel8Values, "strokeNumber", strokeNumber, "outletProduct", convertReplenishmentMethod(replenishmentMethod));
	}

	@RequestMapping(value = "/v1/details/barcodes", method = RequestMethod.POST , consumes = {"application/json"})
	public ResponseEntity<ProductsList> getProductsByBarcodes(@Valid @RequestBody final BarcodesListWrapper barcodes, @RequestParam(required = false, value = "stroke", defaultValue = "") final String stroke, @RequestParam(required = false,
			value = "colourCode", defaultValue = "") final String colourCode, @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod) {
		validateSearchRequest(schemaBarcodesRequestPath, barcodes);
		return new ResponseEntity<>(new ProductsList(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes.getBarcode(), stroke, colourCode, convertReplenishmentMethod(replenishmentMethod))), HttpStatus.OK);
	}

	private ResponseEntity<ProductList> getProductListingByAttributeValuesWithOptionalFilter(final Pageable pageable, final SearchableValues searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
		final PageImpl<ProductListing> productListings = (PageImpl<ProductListing>) productService.getProductListingByAttributeWithOptionalFilter(pageable, searchValues.getSearchAttribute(), searchValues.getSearchValues(), filter, filterValue, filter2, filterValue2);
		return new ResponseEntity<>(new ProductList(productListings), HttpStatus.OK);
	}

	private ResponseEntity<ProductListingList> getProductListingByAttributeValuesWithOptionalFilter(final SearchableValues searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
		final List<ProductListing> productListings = productService.getProductListingByAttributeWithOptionalFilter(searchValues.getSearchAttribute(), searchValues.getSearchValues(), filter, filterValue, filter2, filterValue2);
		return new ResponseEntity<>(new ProductListingList(productListings), HttpStatus.OK);
	}

	public ResponseEntity<ProductsList> getProductsByAttributeValues(final SearchableValues searchValues) {
		return new ResponseEntity<>(new ProductsList(productService.getProductByAttribute(searchValues.getSearchAttribute(), searchValues.getSearchValues())), HttpStatus.OK);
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

	private String convertReplenishmentMethod(final String replenishmentMethod) {
		if ("outlet".equalsIgnoreCase(replenishmentMethod)) {
			return "Y";
		} else if ("mainChain".equalsIgnoreCase(replenishmentMethod)) {
			return  "N";
		} else {
			return replenishmentMethod;
		}
	}

	private ResponseEntity<ProductsList> getProductsListResponseEntity(final @Valid @RequestBody ProductIds productIds, final @RequestParam(required = false, value = "stroke", defaultValue = "") String stroke,
																	   final @RequestParam(required = false, value = "colourCode", defaultValue = "") String colourCode,
																	   final @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") String replenishmentMethod) {
		validateSearchRequest(schemaProductIdsRequestPath, productIds);
		return new ResponseEntity<>(new ProductsList(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds.getProductId(), stroke, colourCode, convertReplenishmentMethod(replenishmentMethod))), HttpStatus.OK);
	}
}