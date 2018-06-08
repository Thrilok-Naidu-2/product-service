package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductReferenceDataUpdater;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String>, ProductReferenceDataUpdater {
	public Product findByProductId(String productId);

	public List<Product> findAllByProductIdIn(List<String> productIds);
}
