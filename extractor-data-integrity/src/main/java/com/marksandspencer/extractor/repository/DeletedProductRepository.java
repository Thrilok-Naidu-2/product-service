package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.DeletedProduct;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface DeletedProductRepository extends MongoRepository<DeletedProduct, String> {
    List<DeletedProduct> findAllByProductIdIn(List<String> articles);

    List<DeletedProduct> findProductByLastUpdatedSourceBetweenAndProductIdIn(Instant startTime, Instant endTime, List<String> articles);

}
