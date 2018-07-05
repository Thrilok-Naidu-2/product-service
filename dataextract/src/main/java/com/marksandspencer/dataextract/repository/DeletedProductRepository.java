package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.DeletedProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;

public interface DeletedProductRepository extends MongoRepository<DeletedProduct, String> {

	Page<DeletedProduct> findByLastUpdatedSourceAfter(Instant instant, Pageable pageable);

}
