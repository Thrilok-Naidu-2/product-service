package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.ProductReconciliation;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductReconciliationRepository extends MongoRepository<ProductReconciliation, String> {

}
