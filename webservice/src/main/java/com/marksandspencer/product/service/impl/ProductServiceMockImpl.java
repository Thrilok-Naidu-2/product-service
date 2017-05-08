package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class ProductServiceMockImpl implements ProductService {

	@Override
	public ArrayList<ProductListing> getProductsListings() {
		return ProductFactory.getProductList();
	}

	@Override
	public Product getProductByProductId(final String productId) {
		return ProductFactory.getProduct();
	}

	@Override
	public Product addProduct(final Product product) {
		return ProductFactory.getProduct();
	}

	@Override
	public Product updateProduct(final Product product) {
		return ProductFactory.getProduct();
	}

	@Override
	public boolean existsByProductId(final String productId) {
		return true;
	}

	@Override
	public void deleteByProductId(final String productId) {
	}

	@Override
    public Product getProductByBarcodeAndStatus(final String barcode, final String status) {
		return ProductFactory.getProduct();
	}

	public ArrayList<ProductListing> searchProducts(final String productDescription, final String productId) {
		return ProductFactory.getProductList();
	}
}
