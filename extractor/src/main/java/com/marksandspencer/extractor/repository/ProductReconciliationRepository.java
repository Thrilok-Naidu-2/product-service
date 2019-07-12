package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductReconciliationRepository extends MongoRepository<ProductReconciliation, String> {
	ProductReconciliation findByProductId(String productId);

}
