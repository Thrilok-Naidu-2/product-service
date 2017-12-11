package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;

public interface ProductRepositoryValidation {

	public Product saveWithValidation(Product product);
}
