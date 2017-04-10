package com.marksandspencer.product.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.github.fge.jsonschema.main.JsonValidator;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductList;
import com.marksandspencer.product.domain.response.MessageResponse;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.IOException;
import java.net.URL;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json", "application/xml"})
public class ProductController {

	private final ProductService productService;

    public ProductController(final ProductService productService) {
        this.productService = productService;
    }

	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
	public ResponseEntity<ProductList> getAllProducts() {
		return new ResponseEntity<ProductList>(new ProductList(productService.getProductsListings()), HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/{productId}", method = RequestMethod.GET)
	public ResponseEntity<Product> getProductByProductId(@PathVariable final String productId) {
		return new ResponseEntity<Product>(productService.getProductById(productId), HttpStatus.OK);
	}

	/**
	 * This controller method is to post a new service into the database.  It checks the json against our contracted json.
	 *
	 * @param product attempted json of a new service
	 * @return A success or failure message.
	 */
	@RequestMapping(value = "/v1/{productId}", method = RequestMethod.PUT, consumes = {"application/json", "application/xml"})
	public ResponseEntity<MessageResponse> addProduct(@PathVariable final String productId, @Valid @RequestBody final Product product) {
		final MessageResponse msg = new MessageResponse();
		try {
			final ProcessingReport report = getJsonValidationReport(product, ProductService.class.getResource("/contract/raml/put-products-productId.schema.json"));
			if (report.isSuccess()) {
				productService.addProduct(product);
				msg.setMessage("Successful Addition");
				return new ResponseEntity<MessageResponse>(msg, HttpStatus.CREATED);
			} else {
				msg.setMessage(report.toString());
				return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
			}
		} catch (final IOException ex) {
        	msg.setMessage("Unable to load json schema");
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	@RequestMapping(value = "/v1/{productId}", method = RequestMethod.POST , consumes = {"application/json", "application/xml"})
	public ResponseEntity<MessageResponse> update(@PathVariable final String productId, @Valid @RequestBody final Product product) {
		final MessageResponse msg = new MessageResponse();
		try {
			final ProcessingReport report = getJsonValidationReport(product, ProductService.class.getResource("/contract/raml/post-products-productId.schema.json"));
			if (report.isSuccess()) {
				productService.updateProduct(product);
				msg.setMessage("Successfully updated Product");
				return new ResponseEntity<MessageResponse>(msg, HttpStatus.OK);
			} else {
				msg.setMessage(report.toString());
				return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
			}
		} catch (IOException e) {
			msg.setMessage("Unable to load json schema");
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	@RequestMapping(value = "/v1/{productId}", method = RequestMethod.DELETE )
	public ResponseEntity<MessageResponse> delete(@PathVariable final String productId) {
		final MessageResponse msg = new MessageResponse();
		if (productService.existsByProductId(productId)) {
			productService.deleteByProductId(productId);
			msg.setMessage("Service has been successfully deleted");
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.OK);
		} else {
			msg.setMessage("Unable to find the given Product Id for deletion:" + productId);
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	private ProcessingReport getJsonValidationReport(final Object product, final URL schemaUrl) throws IOException {
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromURL(schemaUrl);
		final JsonNode node = mapper.valueToTree(product);
		final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
		return validator.validateUnchecked(schema, node, true);
	}

	@ExceptionHandler(ProductAlreadyExistsException.class)
	public ResponseEntity<MessageResponse> serviceAlreadyExistsExceptionHandler(final ProductAlreadyExistsException ex) {
		return new ResponseEntity<MessageResponse>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(NoProductFoundException.class)
	public ResponseEntity<MessageResponse> noServiceFoundExceptionHandler(final NoProductFoundException ex) {
		return new ResponseEntity<MessageResponse>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}
}
