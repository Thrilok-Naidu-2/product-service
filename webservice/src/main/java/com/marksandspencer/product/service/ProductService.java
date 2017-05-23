package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

	Page<ProductListing> getProductsListings(final Pageable pageable);

	Product getProductByProductId(final String productId);

	//List<Product> getProductByProductId(final List<String> productIds);

	List<Product> getProductByAttribute(final String attribute, final List<String> values);

	Product addProduct(final Product product);

	Product updateProduct(final Product product);

	boolean existsByProductId(final String productId);

	void deleteByProductId(final String productId);

	Product getProductByBarcodeAndStatus(final String barcode, final String status);

	Page<ProductListing> searchProducts(final String productDescription, final String productId, final Pageable pageable);
}
