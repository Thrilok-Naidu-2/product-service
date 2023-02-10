package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.DeletedFirstliveProduct;
import com.marksandspencer.extractor.domain.persistence.DeletedProduct;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface DeletedProductFirstliveRepository extends MongoRepository<DeletedFirstliveProduct, String> {


    List<DeletedFirstliveProduct> findByStatusAndLastUpdatedBetween (final String status, Instant startTime, Instant endTime);

}
