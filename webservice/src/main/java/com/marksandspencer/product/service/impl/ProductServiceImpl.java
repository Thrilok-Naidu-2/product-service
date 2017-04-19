package com.marksandspencer.product.service.impl;


import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.ProductService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;

	public ProductServiceImpl(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public ArrayList<ProductListing> getProductsListings() {
		return productRepository.findAll().stream()
				.map(r -> new ProductListing(r.getProductId(), r.getName(), r.getDescription()))
				.collect(Collectors.toCollection(ArrayList::new));
	}

	@Override
	public Product getProductById(final String productId) {
		return productRepository.findByProductId(productId);
	}

	@Override
	public Product addProduct(final Product product) {
		if (this.existsByProductId(product.getProductId())) {
			throw new ProductAlreadyExistsException("The given product already exists");
		}
		save(product);
		return product;
	}

	@Override
	public Product updateProduct(final Product product) {
		if (this.existsByProductId(product.getProductId())) {
			product.setProductId(this.getProductById(product.getProductId()).getProductId());
			save(product);
		} else {
			throw new NoProductFoundException("Unable to find the given Product:" + product.getProductId());
		}
		return product;
	}

	@Override
	public boolean existsByProductId(final String productId) {
		return productRepository.findByProductId(productId) != null && StringUtils.isNotEmpty(productRepository.findByProductId(productId).getProductId());
	}

	@Override
	public void deleteByProductId(final String productId) {
		productRepository.delete(productRepository.findByProductId(productId).getProductId());
	}

	@Override
	public String getProductId(String barcode, String status) {
		return null;
	}

	private void save(final Product Product) {
        productRepository.save(Product);
    }
}
