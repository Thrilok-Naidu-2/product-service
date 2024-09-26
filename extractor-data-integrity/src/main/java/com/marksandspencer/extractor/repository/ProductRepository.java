package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    List<Product> findProductByLastUpdatedSourceBetweenAndProductIdIn(Instant startTime, Instant endTime, List<String> articles);

    List<Product> findAllByProductIdIn(List<String> articles);
}

