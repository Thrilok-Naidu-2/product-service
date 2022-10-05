package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.DeletedProduct;
import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DeletedProductRepository extends MongoRepository<DeletedProduct, String> {
    List<DeletedProduct> findAllByProductIdIn(List<String> articles);

    List<Product> findProductByLastUpdatedSourceBetweenAndProductId(long startTime, long endTime, List<String> articles);

}
