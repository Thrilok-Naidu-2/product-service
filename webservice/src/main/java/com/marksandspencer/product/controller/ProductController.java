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
import com.marksandspencer.product.domain.response.MessageResponse;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.service.ProductService;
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
	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
	public ResponseEntity<ProductList> getAllProducts() {
		return new ResponseEntity<>(new ProductList(productService.getProductsListings()), HttpStatus.OK);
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
     * Get ProductId based on UoM (barcode) or creationStatus.
     * @param UoM is a product identifier.
     * @param creationStatus is product active.
     * @return the Artilce No of the product.
     */
	@RequestMapping(value = "/v1/details", method = RequestMethod.GET)
	public ResponseEntity<String> getProductId(@RequestParam(value = "UoM", required = false ) final String UoM,
                                               @RequestParam(value = "creationStatus", required = false ) final String creationStatus) {
		return new ResponseEntity<>(productService.getArticleNoByUoM(UoM, creationStatus), HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/details", method = RequestMethod.POST , consumes = {"application/json", "application/xml"})
	public ResponseEntity getProductId(@Valid @RequestBody final ProductIds productIds) {
		final MessageResponse msg = new MessageResponse();
		try {
			final ProcessingReport report = getJsonValidationReport(productIds);
			if (report.isSuccess()) {
				return new ResponseEntity<>(productService.getProductByArticleNo(productIds.getProductId()), HttpStatus.OK);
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
