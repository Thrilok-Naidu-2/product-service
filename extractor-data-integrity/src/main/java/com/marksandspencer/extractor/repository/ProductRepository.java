package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.projection.ProductIdWithCategory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;


/**
 * This class is the list of mongo queries that return Product objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductRepository extends MongoRepository<Product, String>, ProductRepositoryDistinct {

	List<ProductIdWithCategory> findProductByLastUpdatedSourceBetweenAndSourceTransactionIdIn(Instant startTime, Instant endTime, List<String> iDocsListFromSap);
}
