package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.ProductMetaService;
import org.springframework.stereotype.Service;

@Service
public class ProductMetaServiceImpl implements ProductMetaService {

	private final ProductRepository productRepository;

	public ProductMetaServiceImpl(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public ProductCountResponse getProductsCount() {
		return new ProductCountResponse(productRepository.count());
	}
}
