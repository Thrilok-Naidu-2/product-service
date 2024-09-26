package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductDeletedRepository extends MongoRepository<ProductDeleted, String> {
    public ProductDeleted findByProductId(String productId);
}
