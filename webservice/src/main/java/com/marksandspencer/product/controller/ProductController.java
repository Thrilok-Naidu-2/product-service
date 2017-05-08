package com.marksandspencer.product.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.github.fge.jsonschema.main.JsonValidator;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductIds;
import com.marksandspencer.product.domain.ProductList;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.ProductsList;
import com.marksandspencer.product.domain.response.MessageResponse;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.service.ProductService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URL;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json", "application/xml"})
public class ProductController {

	private final ProductService productService;

	private final String schemaUrl = "/contract/raml/details-products-productIds.schema.json";

	ProductController(final ProductService productService) {
		this.productService = productService;
	}

    /**
     * Get Product Listing.
     * @return {@link ProductList}
     */

	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). " +
							"Default sort order is ascending. " +
							"Multiple sort criteria are supported.")
	})
	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
	public ResponseEntity<ProductList> getAllProducts(final Pageable pageable) {
		final Page<ProductListing> pl =  productService.getProductsListings(pageable);
		return new ResponseEntity(pl,  HttpStatus.OK);
	}

    /**
     * Get Product based on articleNo.
     * @param articleNo is id of product.
     * @return {@link Product}
     */
	@RequestMapping(value = "/v1/{articleNo}", method = RequestMethod.GET)
	public ResponseEntity<Product> getProductByArticleNo(@PathVariable final String articleNo) {
		return new ResponseEntity<>(productService.getProductByArticleNo(articleNo), HttpStatus.OK);
	}

    /**
     * Get Product based on barcode and status.
     * @param barcode is a product identifier.
     * @param status is product active.
     * @return {@link Product}
     */
	@RequestMapping(value = "/v1/details", method = RequestMethod.GET)
	public ResponseEntity<Product> getArticleNo(@RequestParam(value = "barcode", required = false ) final String barcode,
                                               @RequestParam(value = "status", required = false ) final String status) {
		return new ResponseEntity<>(productService.getProductByBarcodeAndStatus(barcode, status), HttpStatus.OK);
	}

	/**
	 * Search Product.
	 * @return {@link ProductList}
	 */
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). " +
							"Default sort order is ascending. " +
							"Multiple sort criteria are supported.")
	})
	@RequestMapping(value = "/v1/search", method = RequestMethod.GET)
	public ResponseEntity<ProductList> searchProducts(final Pageable pageable , @RequestParam(value = "productDescription", required = false) final String descriptionRegex, @RequestParam(value = "productCode", required = false) final String codeRegex) {

		final Page<ProductListing> pl = productService.searchProducts(descriptionRegex, codeRegex, pageable);
		return new ResponseEntity(new ProductList((PageImpl<ProductListing>) pl), HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/details", method = RequestMethod.POST , consumes = {"application/json", "application/xml"})
	public ResponseEntity getProductId(@Valid @RequestBody final ProductIds productIds) {
		final MessageResponse msg = new MessageResponse();
		try {
			final ProcessingReport report = getJsonValidationReport(productIds);
			if (report.isSuccess()) {
				return new ResponseEntity<>(new ProductsList(productService.getProductByArticleNo(productIds.getProductId())), HttpStatus.OK);
			} else {
				msg.setMessage(report.toString());
				return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
			}

		} catch (IOException e) {
			msg.setMessage("Unable to load json schema");
			return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	@ExceptionHandler(NoProductFoundException.class)
	public ResponseEntity<MessageResponse> noServiceFoundExceptionHandler(final NoProductFoundException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}

	private ProcessingReport getJsonValidationReport(final Object productIds) throws IOException {
		final URL schemaUrl =  ProductIds.class.getResource(this.schemaUrl);
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromURL(schemaUrl);
		final JsonNode node = mapper.valueToTree(productIds);
		final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
		return validator.validateUnchecked(schema, node, true);
	}
}
