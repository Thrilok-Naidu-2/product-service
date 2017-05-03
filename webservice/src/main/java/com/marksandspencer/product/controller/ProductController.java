package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.PageWrapper;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductList;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.response.MessageResponse;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
	/*@RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
	public ResponseEntity<Page<ProductListing>> getAllProducts(final Pageable pageable) {
		return new ResponseEntity<Page<ProductListing>>(productService.getProductsListings(pageable),  HttpStatus.OK);
		//return new ResponseEntity<>(new ProductList(productService.getProductsListings(pageable)),  HttpStatus.OK);
	}*/

	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
	public ResponseEntity<ProductListing> getAllProducts(final Pageable pageable) {
		//return new ResponseEntity<Page<ProductListing>>(productService.getProductsListings(pageable),  HttpStatus.OK);
		//PageImpl pageImpl = (PageImpl<ProductListing>) productService.getProductsListings(pageable);
		//final List<ProductListing> bobProductList = pageImpl.getContent();

		//final ProductList productList = new ProductList(pageImpl);
		//System.out.println("product list is :" + productList.toString());
		//System.out.println("Page content is :" + pageImpl.getContent());
		//final ResponseEntity responseEntity = new ResponseEntity(productList, HttpStatus.OK);
		//return responseEntity;


		// new bit for xml page issue
		final PageWrapper<ProductListing> pagewrapper;
		//pagewrapper = productService.getProductsListings(pageable);
		//PageWrapper<ProductListing> page = new PageWrapper<ProductListing>  (productService.getProductsListings(pageable), "");

		return new ResponseEntity(new PageWrapper<ProductListing>  ( productService.getProductsListings(pageable), ""),  HttpStatus.OK);


		//return new ResponseEntity<>(new ProductList((PageImpl<ProductListing>) productService.getProductsListings(pageable)),  HttpStatus.OK);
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
	@RequestMapping(value = "/v1/search", method = RequestMethod.GET)
	public ResponseEntity<ProductList> searchProducts(final Pageable pageable , @RequestParam(value = "productDescription", required = false) final String descriptionRegex, @RequestParam(value = "productCode", required = false) final String codeRegex) {
		//return new ResponseEntity<ProductList>()
		 //return new ResponseEntity<Page<ProductListing>>(productService.searchProducts(descriptionRegex, codeRegex, pageable), HttpStatus.OK);
		return new ResponseEntity(productService.searchProducts(descriptionRegex, codeRegex, pageable), HttpStatus.OK);
	}


	@ExceptionHandler(NoProductFoundException.class)
	public ResponseEntity<MessageResponse> noServiceFoundExceptionHandler(final NoProductFoundException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}
}
