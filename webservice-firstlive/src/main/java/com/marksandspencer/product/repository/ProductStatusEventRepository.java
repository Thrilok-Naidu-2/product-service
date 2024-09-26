package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.ProductStatusEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * This class is the list of mongo queries that return Product objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductStatusEventRepository extends MongoRepository<ProductStatusEvent, String> {

    ProductStatusEvent findByProductIdAndStatus(final String productId, final String status);

    List<ProductStatusEvent> findByProductIdInAndStatus(final List<String> productIds, final String status);

    Page<ProductStatusEvent> findByStatus(final Pageable pageable, final String status);
}
