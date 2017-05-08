package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;

import java.util.ArrayList;

public interface ProductService {

	ArrayList<ProductListing> getProductsListings();

	Product getProductByProductId(final String productId);

	Product addProduct(final Product product);

	Product updateProduct(final Product product);

	boolean existsByProductId(final String productId);

	void deleteByProductId(final String productId);

	Product getProductByBarcodeAndStatus(final String barcode, final String status);

	ArrayList<ProductListing> searchProducts(final String productDescription, final String productId);
}
