package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.wrappers.response.SourceTransactionIds;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * This class is the list of mongo queries that return Product objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductRepository extends MongoRepository<Product, String>, ProductRepositoryDistinct {

	@Query(value = "{?0 : {$gte : ?1 , $lt : ?2 }}")
	List<SourceTransactionIds> findSourceTransactionIdsForDateRange(String lastUpdated, String from, String to);
}
