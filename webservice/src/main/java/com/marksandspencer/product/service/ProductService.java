package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

public interface ProductService {

	Page<ProductListing> getProductsListings(final Pageable pageable);

	Product getProductByArticleNo(final String articleNo);

	List<Product> getProductByArticleNo(final List<String> articleNos);

	Product addProduct(final Product product);

	Product updateProduct(final Product product);

	boolean existsByArticleNo(final String articleNo);

	void deleteByArticleNo(final String articleNo);

	Product getProductByBarcodeAndStatus(final String barcode, final String status);

	Page<ProductListing> searchProducts(final String productDescription, final String productCode, final Pageable pageable);
}
