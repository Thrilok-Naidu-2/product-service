package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class ProductServiceMockImpl implements ProductService {

	@Override
	public Page<ProductListing> getProductsListings(final Pageable pageable) {
		//return ProductFactory.getProductList();
		return ProductFactory.getProductList(); //TODO fix this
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

	public Page<ProductListing> searchProducts(final String productDescription, final String productCode, final Pageable pageable) {
		return null;
	}
}
