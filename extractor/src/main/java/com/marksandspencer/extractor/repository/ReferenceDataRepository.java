package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReferenceDataRepository extends MongoRepository<ProductReferenceData, String> {
}
