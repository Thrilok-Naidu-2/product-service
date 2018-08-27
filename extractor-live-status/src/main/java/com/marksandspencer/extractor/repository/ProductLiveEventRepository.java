package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.LiveProduct;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductLiveEventRepository extends MongoRepository<LiveProduct, String> {
	LiveProduct findByProductId(String productId);
}
