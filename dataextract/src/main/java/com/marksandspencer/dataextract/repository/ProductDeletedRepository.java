package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.deletedupc.ProductDeleted;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;

public interface ProductDeletedRepository extends MongoRepository<ProductDeleted, String> {

    Page<ProductDeleted> findByLastUpdatedSourceAfter(Instant instant, Pageable pageable);

    long countByLastUpdatedSourceAfter(Instant queryTime);
}
