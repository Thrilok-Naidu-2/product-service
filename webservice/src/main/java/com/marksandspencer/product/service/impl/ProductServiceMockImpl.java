package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceMockImpl implements ProductService {

	@Override
	public ArrayList<ProductListing> getProductsListings() {
		return ProductFactory.getProductList();
	}

	@Override
	public List<Product> getProductByArticleNo(final List<String> articleNo) {
		return ProductFactory.getProductsList();
	}

	public Product getProductByArticleNo(final String articleNo) {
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
	public boolean existsByArticleNo(final String articleNo) {
		return true;
	}

	@Override
	public void deleteByArticleNo(final String articleNo) {
	}

	@Override
    public Product getProductByBarcodeAndStatus(final String barcode, final String status) {
		return ProductFactory.getProduct();
	}

	public ArrayList<ProductListing> searchProducts(final String productDescription, final String productCode) {
		return ProductFactory.getProductList();
	}
}
