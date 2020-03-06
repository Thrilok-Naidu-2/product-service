package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	List<Product> findProductByLastUpdatedSourceBetween(Instant startTime, Instant endTime);

	List<Product> findAllByProductIdIn(List<String> articles);
}

