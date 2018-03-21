package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.ProductPack;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPackRepository extends MongoRepository<ProductPack, String> {

    Page<ProductPack> findByProductId(Pageable pageable, String productId);
}
