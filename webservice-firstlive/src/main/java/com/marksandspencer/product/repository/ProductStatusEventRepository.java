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

	ProductStatusEvent findByProductIdAndStatusAndFirstStatusEvent(final String productId, final String status, final boolean firstStatusEvent);

	List<ProductStatusEvent> findByProductIdInAndStatusAndFirstStatusEvent(final List<String> productIds, final String status, final boolean firstStatusEvent);

	Page<ProductStatusEvent> findByStatusAndFirstStatusEvent(final Pageable pageable, final String status, final boolean firstStatusEvent);
}
