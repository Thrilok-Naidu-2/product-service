package com.marksandspencer.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductEnums;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.request.Grouping;
import com.marksandspencer.product.domain.wrappers.request.BarcodesListWrapper;
import com.marksandspencer.product.domain.wrappers.request.HierarchyLevel8Values;
import com.marksandspencer.product.domain.wrappers.request.ProductIds;
import com.marksandspencer.product.domain.wrappers.request.SearchableValues;
import com.marksandspencer.product.domain.wrappers.request.StrokeNumbers;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.domain.wrappers.response.GroupListing;
import com.marksandspencer.product.domain.wrappers.response.ProductList;
import com.marksandspencer.product.domain.wrappers.response.ProductListingList;
import com.marksandspencer.product.domain.wrappers.response.ProductsList;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.service.ProductService;
import com.marksandspencer.utils.json.util.JsonValidationUtils;
import com.networknt.schema.ValidationMessage;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json"})
public class ProductController {

    private static final String RAML_REQUEST_PATH = "contract/raml/requests";

    private static final String SCHEMA_PRODUCT_IDS_REQUEST_PATH = "request-details-products-productIds.schema.json";

    private static final String SCHEMA_HIERARCHY_LEVEL_8_VALUES_REQUEST_PATH = "request-post-hierarchy-level-8-values.schema.json";

    private static final String SCHEMA_BARCODES_REQUEST_PATH = "request-details-products-barcodes.schema.json";

    private static final String SCHEMA_STROKE_NUMBERS_REQUEST_PATH = "request-post-stroke-numbers.schema.json";

    private static final String STROKE_NUMBER = "strokeNumber";

    private static final String REPLENISHMENT = "outletProduct";

    private final ProductService productService;

    @Value("${paging.postHierarchyLevel8Values.size.max}")
    private Integer maximumPageSizePostHierarchyLevel8Values = 100;

    private final JsonValidationUtils jsonValidationUtils = new JsonValidationUtils(RAML_REQUEST_PATH, new ObjectMapper());



    ProductController(final ProductService productService) {
        this.productService = productService;
    }

    /**
     * Get Product Listing.
     *
     * @return {@link ProductList}
     */
    @Operation(summary = "This will return a list of all the products with some key attributes and the hypermedia for paging.")
    @RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<ProductList> getAllProducts(final Pageable pageable,
                                                      @RequestParam(value = "updatedFromDate", required = false) final String updatedFromDate,
                                                      @RequestParam(value = "updatedToDate", required = false) final String updatedToDate,
                                                      @Parameter(description = "Available values : ClothingAndHome,Foods,Outlet") @RequestParam(value = "assortmentListType", required = false) final String assortmentListType
                                                      ) {
        return new ResponseEntity(new ProductList((PageImpl<ProductListing>) productService.getProductsListings(pageable, updatedFromDate, updatedToDate, assortmentListType)), HttpStatus.OK);
    }

    /**
     * Get Product based on productId.
     *
     * @param productId is id of product.
     * @return {@link Product}
     */
    @Operation(summary = "Returns the Basic Product details")
    @RequestMapping(value = "/v1/id/{productId}", method = RequestMethod.GET)
    public ResponseEntity<Product> getProductByProductId(@PathVariable final String productId) {
        return new ResponseEntity<>(productService.getProductByProductId(productId), HttpStatus.OK);
    }

    @Operation(summary = "Returns the bom details of the Product")
    @RequestMapping(value = "/v1/bom/id/{productId}", method = RequestMethod.GET)
    public ResponseEntity<ProductWithBom> getBillOfMaterialByProductId(@PathVariable final String productId) {
        return new ResponseEntity<>(productService.getBomByProductId(productId), HttpStatus.OK);
    }

    @Operation(summary = "Returns the list of products holding same bill of materials.")
    @RequestMapping(value = "/v1/details/bom/{bomId}", method = RequestMethod.GET)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<ProductList> getProductsByBomId(final Pageable pageable, @PathVariable final String bomId) {
        final ProductList productList = new ProductList((PageImpl<ProductListing>) productService.getProductsByBomId(pageable, bomId));
        return new ResponseEntity(productList, HttpStatus.OK);
    }

    /**
     * Search Product.
     *
     * @return {@link ProductList}
     */
    @Operation(summary = "This will return a with-paging listing of all the products that contain a match from the regex")
    @RequestMapping(value = "/v1/search", method = RequestMethod.GET)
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
            @Parameter(description = "Available values : upc,shortcode,ean13,ean8,upcA") @RequestParam(value = "barcodeType", required = false) final String barcodeTypeRegex,
            @RequestParam(value = "strokeNumber", required = false) final String strokeRegex,
            @RequestParam(value = "colourCode", required = false) final String colourCodeRegex,
            @Parameter(description = "Available values : ClothingAndHome,Foods,Outlet") @RequestParam(value = "assortmentListType", required = false) final String assortmentListTypeRegex,
            @RequestParam(value = "status", required = false) final String statusRegex,
            @RequestParam(value = "updatedFromDate", required = false) final String updatedFromDateRegex,
            @RequestParam(value = "updatedToDate", required = false) final String updatedToDateRegex) {


        final ProductList productList = new ProductList((PageImpl<ProductListing>) productService.searchProductsByParamValueRegex(idRegex, descriptionRegex, barcodeRegex, barcodeTypeRegex, strokeRegex, colourCodeRegex, assortmentListTypeRegex, statusRegex,
                updatedFromDateRegex, updatedToDateRegex, pageable));

        return new ResponseEntity(productList, HttpStatus.OK);
    }

    @Operation(summary = "List of Product ids for the passed hierarchy level 8 values Grouped by provided attribute and optionally filtered by stroke number")
    @RequestMapping(value = "/v1/grouping/items", params = "grouping", method = RequestMethod.POST)
    public ResponseEntity<GroupList> getGroupsByGroupingWithHierarchyLevel8WithOptionalStrokeFilter(
            @RequestParam(value = "grouping") final String grouping, @RequestParam(required = false, value = "stroke", defaultValue = "") final String strokeNumber, @Valid @RequestBody final HierarchyLevel8Values hierarchyLevel8Values) {
        final GroupList groups = productService.getGroupsByGroupingWithAttributeWithOptionalFilter(grouping, "", "hierarchyLevel8", hierarchyLevel8Values.getHierarchyLevel8(), STROKE_NUMBER, strokeNumber, "", "");
        return new ResponseEntity(groups, HttpStatus.OK);
    }

    @Operation(summary = "TACTICAL DO NOT Re-use, as should be refactored to use /listings Product ids based on the passed hierarchy level 8 value Optionally filtered by stroke number and/or replenishment method")
    @RequestMapping(value = "/v1/listing/items", method = RequestMethod.POST, consumes = {"application/json"})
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
        validateSearchRequest(SCHEMA_HIERARCHY_LEVEL_8_VALUES_REQUEST_PATH, hierarchyLevel8Values);
        final Pageable limitedPageable = PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), maximumPageSizePostHierarchyLevel8Values), pageable.getSort());
        return getProductListingByAttributeValuesWithOptionalFilter(limitedPageable, hierarchyLevel8Values, STROKE_NUMBER, strokeNumber, REPLENISHMENT, convertReplenishmentMethod(replenishmentMethod));
    }

    @Operation(summary = "List of product IDs for the passed stroke numbers Grouped by provided attribute and optionally filtered by colour code")
    @RequestMapping(value = "/v1/grouping/strokes", params = "grouping", method = RequestMethod.POST)
    @ApiOperation(value = "/v1/grouping/strokes", nickname = "POST_strokes_grouping")
    public ResponseEntity<GroupList> getGroupsByGroupingWithStrokeNumberWithOptionalColourCodeFilter(
            @RequestParam(value = "grouping") final String grouping, @RequestParam(required = false, value = "colourCode", defaultValue = "") final String colourCode, @Valid @RequestBody final StrokeNumbers strokeNumbers) {
        final GroupList groups = productService.getGroupsByGroupingWithAttributeWithOptionalFilter(grouping, "", STROKE_NUMBER, strokeNumbers.getStrokeNumber(), "colourCode", colourCode, "", "");
        return new ResponseEntity<>(groups, HttpStatus.OK);
    }

    @Operation(summary = "TACTICAL DO NOT Re-use, as should be refactored to use /listings Product ids for the passed stroke numbers Optionally filtered by colour code and/or replenishment method")
    @RequestMapping(value = "/v1/listing/strokes", method = RequestMethod.POST, consumes = {"application/json"})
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
        validateSearchRequest(SCHEMA_STROKE_NUMBERS_REQUEST_PATH, strokeNumbers);
        final Pageable limitedPageable = PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), maximumPageSizePostHierarchyLevel8Values), pageable.getSort());
        return getProductListingByAttributeValuesWithOptionalFilter(limitedPageable, strokeNumbers, "colourCode", colourCode, REPLENISHMENT, convertReplenishmentMethod(replenishmentMethod));
    }

    /**
     * Get Product based on barcode and status.
     *
     * @param barcode is a product identifier.
     * @param status is product active.
     * @return {@link Product}
     */
    @Operation(summary = "Get a product from searching barcodes. This may be one of multiple matches.")
    @RequestMapping(value = "/v1/details", method = RequestMethod.GET)
    public ResponseEntity<Product> getProductByBarcodeAndStatus(@RequestParam(value = "barcode") final String barcode,
                                                                @RequestParam(required = false, value = "status", defaultValue = "") final String status,
                                                                @RequestParam(required = false, value = "barcodeType") final ProductEnums.Barcodes barCodeType) {
        return new ResponseEntity<>(productService.getProductByBarcodeAndStatusAndType(barcode, status, barCodeType == null ? "" : barCodeType.name()), HttpStatus.OK);
    }

    @Operation(summary = "NEEDS REFACTORING - Should be /ids post, and no query parameters Post a list of product Ids and get a list of products back with optional filters.")
    @RequestMapping(value = {"/v1/ids"}, method = RequestMethod.POST, consumes = {"application/json"})
    public ResponseEntity<ProductsList> getProductId(@Valid @RequestBody final ProductIds productIds, @RequestParam(required = false, value = "stroke", defaultValue = "") final String stroke,
                                                     @RequestParam(required = false, value = "colourCode", defaultValue = "") final String colourCode, @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod) {
        return getProductsListResponseEntity(productIds, stroke, colourCode, replenishmentMethod);
    }

    @Operation(summary = "Post a list of hierarchy level 8 values to get a list of product listings back. If grouping parameter is given then we get a list of product grouped according to the given hierarchy level 8 values and the grouping given."
            + " When grouping is specified the content-type in the response header changes based on the grouping and corresponding schema is returned. If grouping is not specified listing schema is returned with default content-type With optional filters available.")
    @RequestMapping(value = {"/v1/details/hierarchyLevel8Values"}, method = RequestMethod.POST, consumes = {"application/json"},
            produces = {"application/json", " application/x-group-stroke+json", "application/x-group-stroke-colour+json", " application/x-group-colour+json", " application/x-group-parentProduct+json"})
    @ApiImplicitParams({
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<GroupListing> getProductsByHierarchyLevel8WithStrokeFilter(@Valid @RequestBody final HierarchyLevel8Values hierarchyLevel8Values,
                                                                                     @RequestParam(required = false, value = "grouping") final ArrayList<String> grouping,
                                                                                     @RequestParam(required = false, value = "stroke", defaultValue = "") final String strokeNumber,
                                                                                     @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod) {

        if (grouping != null) {
            return getProductGroupingListResponseEntity(hierarchyLevel8Values, grouping, strokeNumber, replenishmentMethod);
        } else {
            return getProductListingListResponseEntity(hierarchyLevel8Values, strokeNumber, replenishmentMethod);
        }
    }

    private ResponseEntity<GroupListing> getProductGroupingListResponseEntity(final HierarchyLevel8Values hierarchyLevel8Values,
                                                                              final ArrayList<String> grouping,
                                                                              final String strokeNumber,
                                                                              final String replenishmentMethod) {
        HttpHeaders headers = new HttpHeaders();
        String topGrouping = "";
        String nestedGrouping = "";
        if (grouping.size() == 2) {
            topGrouping = grouping.get(0);
            nestedGrouping = grouping.get(1);
        } else if (grouping.size() == 1) {
            topGrouping = grouping.get(0);
        }
        headers.setContentType(MediaType.valueOf(getGroupingContentType(topGrouping, nestedGrouping)));
        final GroupList groups = productService.getGroupsByGroupingWithAttributeWithOptionalFilter(topGrouping, nestedGrouping, "hierarchyLevel8", hierarchyLevel8Values.getHierarchyLevel8(), STROKE_NUMBER, strokeNumber, REPLENISHMENT, convertReplenishmentMethod(replenishmentMethod));
        return new ResponseEntity(groups, headers, HttpStatus.OK);
    }

    private String getGroupingContentType(String topGrouping, String nestedGrouping) {
        String contentType;
        if (topGrouping.equalsIgnoreCase(Grouping.strokeNumber.toString()) && nestedGrouping.isEmpty()) {
            contentType = "stroke";
        } else if (topGrouping.equalsIgnoreCase(Grouping.colourCode.toString()) && nestedGrouping.isEmpty()) {
            contentType = "stroke-colour";
        } else if (topGrouping.equalsIgnoreCase(Grouping.parentProductId.toString()) && nestedGrouping.isEmpty()) {
            contentType = "parentProduct";
        } else if (topGrouping.equalsIgnoreCase(Grouping.parentProductId.toString()) && nestedGrouping.isEmpty()) {
            contentType = "hierarchyLevel8";
        } else if (topGrouping.equalsIgnoreCase(Grouping.strokeNumber.toString()) && nestedGrouping.equalsIgnoreCase(Grouping.colourCode.toString())) {
            contentType = "stroke-colour";
        } else {
            throw new ValidationException(topGrouping + "-" + nestedGrouping + " is not supported.");
        }
        return "application/x-group-" + contentType + "+json";
    }

    private ResponseEntity<GroupListing> getProductListingListResponseEntity(final HierarchyLevel8Values hierarchyLevel8Values,
                                                                             final String strokeNumber,
                                                                             final String replenishmentMethod) {
        validateSearchRequest(SCHEMA_HIERARCHY_LEVEL_8_VALUES_REQUEST_PATH, hierarchyLevel8Values);
        return getProductListingByAttributeValuesWithOptionalFilterForHierarchy(hierarchyLevel8Values, STROKE_NUMBER, strokeNumber, REPLENISHMENT, convertReplenishmentMethod(replenishmentMethod));
    }

    @Operation(summary = "NEEDS REFACTORING - Should be /id post, and no query parameters Post a list of barcodes to get a list of products back with optional filters.")
    @RequestMapping(value = "/v1/details/barcodes", method = RequestMethod.POST, consumes = {"application/json"})
    public ResponseEntity<ProductsList> getProductsByBarcodes(@Valid @RequestBody final BarcodesListWrapper barcodes, @RequestParam(required = false, value = "stroke", defaultValue = "") final String stroke, @RequestParam(required = false,
            value = "colourCode", defaultValue = "") final String colourCode, @RequestParam(required = false, value = "replenishmentMethod", defaultValue = "") final String replenishmentMethod,
                                                              @Parameter(description = "Available values : upc,shortcode,ean13,ean8,upcA") @RequestParam(required = false, value = "barcodeType") final String barCodeType) {
        validateSearchRequest(SCHEMA_BARCODES_REQUEST_PATH, barcodes);
        return new ResponseEntity<>(new ProductsList(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes.getBarcode(), stroke, colourCode, convertReplenishmentMethod(replenishmentMethod), barCodeType)), HttpStatus.OK);
    }

    private ResponseEntity<ProductList> getProductListingByAttributeValuesWithOptionalFilter(final Pageable pageable, final SearchableValues searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        final PageImpl<ProductListing> productListings = (PageImpl<ProductListing>) productService.getProductListingByAttributeWithOptionalFilter(pageable, searchValues.getSearchAttribute(), searchValues.getSearchValues(), filter, filterValue, filter2, filterValue2);
        return new ResponseEntity<>(new ProductList(productListings), HttpStatus.OK);
    }

    private ResponseEntity<GroupListing> getProductListingByAttributeValuesWithOptionalFilterForHierarchy(final SearchableValues searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        final List<ProductListing> productListings =  productService.getProductListingByAttributeWithOptionalFilter(searchValues.getSearchAttribute(), searchValues.getSearchValues(), filter, filterValue, filter2, filterValue2);
        return new ResponseEntity<>(new ProductListingList(productListings), HttpStatus.OK);
    }

    public ResponseEntity<ProductsList> getProductsByAttributeValues(final SearchableValues searchValues) {
        return new ResponseEntity<>(new ProductsList(productService.getProductByAttribute(searchValues.getSearchAttribute(), searchValues.getSearchValues())), HttpStatus.OK);
    }


    private void validateSearchRequest(final String schemaPath, final SearchableValues searchValues) {
        Set<ValidationMessage> jsonValidationMessageSet = jsonValidationUtils.validateObjectAgainstSchema(searchValues, schemaPath);
        if (!jsonValidationMessageSet.isEmpty()) {
            throw new ValidationException(jsonValidationMessageSet.toString());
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
        validateSearchRequest(SCHEMA_PRODUCT_IDS_REQUEST_PATH, productIds);
        return new ResponseEntity<>(new ProductsList(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds.getProductId(), stroke, colourCode, convertReplenishmentMethod(replenishmentMethod))), HttpStatus.OK);
    }
}