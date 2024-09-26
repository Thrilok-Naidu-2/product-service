package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FailedProductStatusEventRepository extends MongoRepository<ProductStatusEvent, String> {

    Page<ProductStatusEvent> findByEventName(String eventName, Pageable pageable);
}