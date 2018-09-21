package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FailedProductStatusEventsRepository extends MongoRepository<ProductStatusEvent, String> {

}