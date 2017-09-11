package com.marksandspencer.stack.repository;

import com.marksandspencer.stack.domain.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * This class is the list of mongo queries that return Product objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductRepository extends MongoRepository<Product, String> {
}
