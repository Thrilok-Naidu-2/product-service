package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.DeletedProduct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class DeletedProductsExtractQueries implements DataExtractQueries<DeletedProduct>{

	private final DeletedProductRepository deletedProductRepository;

	@Autowired
	public DeletedProductsExtractQueries(final DeletedProductRepository deletedProductRepository) {
		this.deletedProductRepository = deletedProductRepository;
	}

	@Override
	public long count() {
		return deletedProductRepository.count();
	}

	@Override
	public Page<DeletedProduct> findAll(final Pageable pageable) {
		return deletedProductRepository.findAll(pageable);
	}
}
