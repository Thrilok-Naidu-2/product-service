package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.projections.ProductBomImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class BomExtractQueries implements DataExtractQueries<ProductBomImpl> {

	private final ProductRepository productRepository;

	@Autowired
	public BomExtractQueries(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public long count() {
		return productRepository.count();
	}

	@Override
	public Page<ProductBomImpl> findAll(final Pageable pageable) {
		return productRepository.findByProductIdNotNull(pageable);
	}
}
