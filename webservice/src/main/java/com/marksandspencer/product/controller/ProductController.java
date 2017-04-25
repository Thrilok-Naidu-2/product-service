package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductList;
import com.marksandspencer.product.domain.response.MessageResponse;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json", "application/xml"})
public class ProductController {

	private final ProductService productService;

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

	/**
	 * Search Product.
	 * @return {@link ProductList}
	 */
	@RequestMapping(value = "/v1/search", method = RequestMethod.GET)
	public ResponseEntity<ProductList> searchProducts(@RequestParam(value = "productDescription", required = false) final String descriptionRegex, @RequestParam(value = "productCode", required = false) final String codeRegex) {
		return new ResponseEntity<>(new ProductList(productService.searchProducts(descriptionRegex, codeRegex)), HttpStatus.OK);
	}

	@ExceptionHandler(NoProductFoundException.class)
	public ResponseEntity<MessageResponse> noServiceFoundExceptionHandler(final NoProductFoundException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}
}
