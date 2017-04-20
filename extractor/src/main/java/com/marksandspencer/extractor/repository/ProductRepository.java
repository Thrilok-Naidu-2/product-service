package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {
	public Product findByArticleNo(String articleNo);
}
