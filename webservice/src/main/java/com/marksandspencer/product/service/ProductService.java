package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;

import java.util.ArrayList;
import java.util.List;

public interface ProductService {

	ArrayList<ProductListing> getProductsListings();

	Product getProductByArticleNo(final String articleNo);

	List<Product> getProductByArticleNo(final List<String> articleNos);

	Product addProduct(final Product product);

	Product updateProduct(final Product product);

	boolean existsByArticleNo(final String articleNo);

	void deleteByArticleNo(final String articleNo);

	Product getProductByBarcodeAndStatus(final String barcode, final String status);

	ArrayList<ProductListing> searchProducts(final String productDescription, final String productCode);
}
