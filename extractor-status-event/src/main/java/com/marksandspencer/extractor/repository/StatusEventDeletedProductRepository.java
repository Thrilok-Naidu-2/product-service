package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.StatusEventEntityDeletedProduct;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusEventDeletedProductRepository extends MongoRepository<StatusEventEntityDeletedProduct, String> {

}
