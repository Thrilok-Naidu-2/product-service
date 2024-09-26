package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.ProductFirstlive;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;


/**
 * This class is the list of mongo queries that return Product objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductFirstliveRepository extends MongoRepository<ProductFirstlive, String> {

    List<ProductFirstlive> findByStatusAndLastUpdatedSourceBetween(final String status, Instant startTime, Instant endTime);

}
