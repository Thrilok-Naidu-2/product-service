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

	@ExceptionHandler(NoProductFoundException.class)
	public ResponseEntity<MessageResponse> noServiceFoundExceptionHandler(final NoProductFoundException ex) {
		return new ResponseEntity<MessageResponse>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}
}
